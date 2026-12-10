package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static ch.admin.bj.swiyu.trust.management.modules.common.date.DateTimeHelper.today;
import static ch.admin.bj.swiyu.trust.management.modules.common.persistence.TransactionManagerNames.MANAGEMENT_TRANSACTION_MANAGER;
import static ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLink.*;
import static ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLinkStatus.ACTIVE;
import static ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLinkStatus.CONFIRMED;
import static ch.admin.bj.swiyu.trust.management.modules.management.domain.details.TrustStatementPartnerLinkType.*;
import static ch.admin.bj.swiyu.trust.management.modules.management.service.TrustStatementMapper.*;

import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditMapper;
import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditPublisher;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.trust.management.modules.common.i18n.ValidLocalizedMapValidator;
import ch.admin.bj.swiyu.trust.management.modules.management.api.*;
import ch.admin.bj.swiyu.trust.management.modules.management.config.statements.DefaultStatementProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.*;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.corebusiness.IssuerTrustRootProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.TrustStatementPartnerLinkType;
import ch.admin.bj.swiyu.trust.management.modules.registry.api.StatementTypeDto;
import ch.admin.bj.swiyu.trust.management.modules.registry.service.TrustRegistryService;
import com.querydsl.core.BooleanBuilder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrustStatementService {

    private static final String SINGLETON_STATEMENT_REASON =
        "Deactivate statement due to re-issuing of singleton statement.";
    private final ObjectMapper objectMapper;
    private final TrustRegistryService trustRegistryService;
    private final TrustStatementPartnerLinkRepository trustStatementPartnerLinkRepository;
    private final TrustStatementPartnerLinkValidator trustStatementPartnerLinkValidator;
    private final JwtStatementDomainService jwtStatementService;
    private final StatusListDomainService statusListDomainService;
    private final StatusListMetadataRepository statusListMetadataRepository;
    private final IssuerTrustRootProperties issuerTrustRootProperties;
    private final DefaultStatementProperties defaultStatementProperties;
    private final NonCompliantActorRepository nonCompliantActorRepository;
    private final NonCompliantActorDidsResolver nonCompliantActorDidsResolver;
    private final ProtectedIssuanceEntryRepository protectedIssuanceEntryRepository;
    private final AuditPublisher auditPublisher;
    private final BusinessPartnerIdentityRepository businessPartnerIdentityRepository;

    private static Supplier<ResourceNotFoundException> partnerLinkNotFound(UUID id) {
        return () -> new ResourceNotFoundException("No partner link found for id %s".formatted(id));
    }

    private static String auditBusinessPartnerId(TrustStatementPartnerLink partnerLink) {
        return partnerLink.getPartnerId() != null ? partnerLink.getPartnerId().toString() : "";
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public Page<TrustStatementPartnerLinkListItemDto> getPartnerLinks(
        TrustStatementPartnerLinkFilterDto filter,
        Pageable pageable
    ) {
        var q = QTrustStatementPartnerLink.trustStatementPartnerLink;
        var where = new BooleanBuilder();
        // Tombstones are technical rows kept only so the status list retains the revoke bit of their index.
        where.and(q.type.ne(STATEMENT_TOMBSTONE));
        if (filter.partnerId() != null) {
            where.and(q.partnerId.eq(filter.partnerId()));
        }
        if (filter.partnerIdIsSet() != null) {
            if (filter.partnerIdIsSet()) {
                where.and(q.partnerId.isNotNull());
            } else {
                where.and(q.partnerId.isNull());
            }
        }
        if (filter.subject() != null) {
            where.and(q.subject.like(filter.subject()));
        }
        if (filter.type() != null) {
            where.and(q.type.eq(toTrustStatementType(filter.type())));
        }
        if (filter.status() != null) {
            where.and(q.status.eq(toTrustStatementPartnerLinkStatus(filter.status())));
        }
        if (filter.createdBy() != null) {
            where.and(q.audit.createdBy.like(filter.createdBy()));
        }
        if (filter.lastModifiedBy() != null) {
            where.and(q.audit.lastModifiedBy.like(filter.lastModifiedBy()));
        }
        return trustStatementPartnerLinkRepository
            .findAll(where, mapPageableWithValidSortProperties(pageable))
            .map(TrustStatementMapper::toTrustStatementPartnerLinkListItemDto);
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public TrustStatementPartnerLinkDto getPartnerLink(UUID submissionId) {
        var partnerLink = trustStatementPartnerLinkRepository
            .findById(submissionId)
            .orElseThrow(partnerLinkNotFound(submissionId));
        if (partnerLink.getType() == STATEMENT_TOMBSTONE) {
            throw partnerLinkNotFound(submissionId).get();
        }
        return toTrustStatementPartnerLinkDto(partnerLink);
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public long count() {
        return trustStatementPartnerLinkRepository.countByTypeNot(STATEMENT_TOMBSTONE);
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public long countByType(TrustStatementTypeDto type) {
        return trustStatementPartnerLinkRepository.countByType(toTrustStatementType(type));
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public TrustStatementPartnerLinkDto deactivateTrustStatement(UUID partnerLinkId, DeactivationRequestDto request) {
        var partnerLink = trustStatementPartnerLinkRepository
            .findById(partnerLinkId)
            .orElseThrow(partnerLinkNotFound(partnerLinkId));
        return deactivateTrustStatement(partnerLink, request);
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER, propagation = Propagation.REQUIRES_NEW)
    public TrustStatementPartnerLinkDto issueAndPublishIdentityV2TrustStatement(@Valid IdentityV2RequestDto request) {
        log.debug("Creating identity v2 trust statement partner link");
        var result = this.issueAndPublishTrustStatement(
            createIdentityV2(
                request.getBusinessPartnerId(),
                request.getSubject(),
                request.getValidFrom(),
                request.getValidUntil(),
                toLanguageMap(request.getEntityName()),
                toIdentityV2RegistryIds(request.getRegistryIds()),
                request.getIsStateActor(),
                statusListDomainService.getNewStatusListEntry()
            )
        );
        return findPartnerLinkById(result.partnerLink().getId());
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER, propagation = Propagation.REQUIRES_NEW)
    public VerificationQueryPublicationResult issueAndPublishVerificationQueryV2TrustStatement(
        @Valid VerificationQueryV2RequestDto request
    ) {
        ValidLocalizedMapValidator.validateLocalizedMap(request.getPurposeName());
        ValidLocalizedMapValidator.validateLocalizedMap(request.getPurposeDescription());
        log.debug("Creating VerificationQuery trust statement partner link");
        var result = this.issueAndPublishTrustStatement(
            createVerificationQueryV2(
                request.getBusinessPartnerId(),
                request.getSubject(),
                request.getValidFrom(),
                request.getValidUntil(),
                toLanguageMap(request.getPurposeName()),
                toLanguageMap(request.getPurposeDescription()),
                toVerificationQueryV2VerificationRequestObject(request.getRequest())
            )
        );
        return new VerificationQueryPublicationResult(
            findPartnerLinkById(result.partnerLink().getId()),
            result.encodedVc()
        );
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public TrustStatementPartnerLinkDto issueAndPublishNonComplianceV2TrustListStatement() {
        // 1/3: deactivate previous active non-compliance-list statements since
        // we re-publish based on current setting of non-compliant actors
        log.debug("Deactivate old TrustListStatementNonComplianceV2 statements since a re-publication is happening...");

        // 2/3: issue and publish new ones
        log.debug("Issue and publish NonComplianceV2TrustListStatement trust statement partner link");
        var nonCompliantActors = nonCompliantActorDidsResolver.resolve(this.nonCompliantActorRepository.findAll());
        var result = this.issueAndPublishTrustStatement(
            createNonComplianceV2(
                issuerTrustRootProperties.businessPartnerId(),
                today().toInstant(),
                today().plus(defaultStatementProperties.nonComplianceTrustListStatement().timeToLive()).toInstant(),
                nonCompliantActors,
                statusListDomainService.getNewStatusListEntry()
            )
        );

        // 3/3: since we disabled some statements, we need to re-publish the statuslist the statements are attached to
        deactivateAllStatementsOfTypeExcept(
            TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2,
            SINGLETON_STATEMENT_REASON,
            result.partnerLink().getId()
        );
        return toTrustStatementPartnerLinkDto(result.partnerLink());
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER, propagation = Propagation.REQUIRES_NEW)
    public TrustStatementPartnerLinkDto issueAndPublishProtectedVerificationAuthorizationV2TrustStatement(
        @Valid ProtectedVerificationAuthorizationV2RequestDto request
    ) {
        log.debug("Creating ProtectedVerificationAuthorizationV2 trust statement partner link");
        var result = this.issueAndPublishTrustStatement(
            createProtectedVerificationAuthorizationV2(
                request.getBusinessPartnerId(),
                request.getSubject(),
                request.getValidFrom(),
                request.getValidUntil(),
                TrustStatementMapper.toProtectedVerificationAuthorizationV2AuthorizableField(
                    request.getAuthorizedFields()
                ),
                statusListDomainService.getNewStatusListEntry()
            )
        );
        return findPartnerLinkById(result.partnerLink().getId());
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER, propagation = Propagation.REQUIRES_NEW)
    public TrustStatementPartnerLinkDto issueAndPublishProtectedIssuanceAuthorizationV2TrustStatement(
        @Valid ProtectedIssuanceAuthorizationV2RequestDto request,
        UUID protectedIssuanceAuthorizationId
    ) {
        log.debug("Creating ProtectedVIssuanceAuthorizationV2 trust statement partner link");
        var result = this.issueAndPublishTrustStatement(
            createProtectedIssuanceAuthorizationV2(
                request.getBusinessPartnerId(),
                request.getSubject(),
                request.getValidFrom(),
                request.getValidUntil(),
                TrustStatementMapper.toProtectedIssuanceAuthorizationDto(request.getCanIssue()),
                statusListDomainService.getNewStatusListEntry(),
                protectedIssuanceAuthorizationId
            )
        );
        return findPartnerLinkById(result.partnerLink().getId());
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public TrustStatementPartnerLinkDto issueAndPublishProtectedIssuanceV2TrustListStatement() {
        // 1/3: delete old statements that become inactive
        log.debug("Deactivate old ProtectedIssuanceV2TrustListStatement partner link");
        var protectedElements = this.protectedIssuanceEntryRepository.findAll();

        // 2/3: issue and publish new statements
        log.debug("Creating ProtectedIssuanceV2TrustListStatement trust statement partner link");
        var result = this.issueAndPublishTrustStatement(
            createProtectedIssuanceV2(
                issuerTrustRootProperties.businessPartnerId(),
                today().toInstant(),
                today().plus(defaultStatementProperties.protectedIssuanceTrustListStatement().timeToLive()).toInstant(),
                ProtectedIssuanceEntryMapper.toProtectedIssuanceV2Details(protectedElements),
                statusListDomainService.getNewStatusListEntry()
            )
        );
        // 3/3: since we disabled some statements, we need to re-publish the statuslist the statements are attached to
        log.debug("Publish deactivation of old ProtectedIssuanceV2TrustListStatements");
        deactivateAllStatementsOfTypeExcept(
            TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2,
            SINGLETON_STATEMENT_REASON,
            result.partnerLink().getId()
        );
        return toTrustStatementPartnerLinkDto(result.partnerLink());
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void deactivateAllStatementsOfTypeAndSubjectExcept(
        TrustStatementTypeDto statementType,
        String reason,
        UUID partnerLinkIdToPreserve,
        String subject
    ) {
        var oldStatements = this.trustStatementPartnerLinkRepository.findAllBySubjectAndTypeInAndStatus(
                subject,
                List.of(TrustStatementMapper.toTrustStatementType(statementType)),
                ACTIVE
            )
            .stream()
            .filter(a -> a.getId().compareTo(partnerLinkIdToPreserve) != 0)
            .toList();
        log.debug("deactivating {} statements of type {}", oldStatements.size(), statementType);
        for (var activeStatement : oldStatements) {
            deactivateTrustStatement(activeStatement, new DeactivationRequestDto(reason));
        }
    }

    /**
     * Removes everything a hard-deleted business partner owns on its trust statements: statements are deactivated
     * first, their public copies in the registry database are deleted, and the management rows become content-free
     * {@code STATEMENT_TOMBSTONE}s. The tombstone keeps the status list position, so the next status list publication
     * still revokes it. Statements are matched by partner id and by the identity's DIDs, because statements created
     * before {@code partner_id} was introduced carry no partner reference. Idempotent: an already tombstoned row is
     * skipped and a missing registry row is not an error.
     */
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void hardDeleteByPartnerId(UUID partnerId) {
        for (var partnerLink : findStatementsOfPartner(partnerId)) {
            if (partnerLink.getType() == STATEMENT_TOMBSTONE) {
                continue;
            }
            if (partnerLink.getStatus() == ACTIVE && registryEntryExists(partnerLink)) {
                deactivateTrustStatement(partnerLink, new DeactivationRequestDto("Business partner hard deleted"));
            } else if (partnerLink.getStatus() == ACTIVE || partnerLink.getStatus() == CONFIRMED) {
                // The public copy is already gone (a previous run deleted it but did not commit the tombstone), or the
                // statement was never published. Either way its content is about to disappear, so it is audited here.
                auditPublisher.deactivateTrustStatement(
                    partnerLink.getId().toString(),
                    auditBusinessPartnerId(partnerLink),
                    partnerLink.getType().name(),
                    0L,
                    AuditMapper.toAuditJson(partnerLink),
                    ""
                );
            }
            trustRegistryService.hardDeleteStatement(partnerLink.getId());

            partnerLink.convertToTombstone();
            trustStatementPartnerLinkRepository.saveAndFlush(partnerLink);
        }
    }

    private boolean registryEntryExists(TrustStatementPartnerLink partnerLink) {
        return trustRegistryService.statementExists(partnerLink.getId());
    }

    private List<TrustStatementPartnerLink> findStatementsOfPartner(UUID partnerId) {
        var trustedIdentifiers = businessPartnerIdentityRepository
            .findById(partnerId)
            .map(BusinessPartnerIdentity::getTrustedIdentifier)
            .orElseGet(Set::of);
        if (trustedIdentifiers.isEmpty()) {
            return trustStatementPartnerLinkRepository.findAllByPartnerId(partnerId);
        }
        return trustStatementPartnerLinkRepository.findAllByPartnerIdOrSubjectIn(partnerId, trustedIdentifiers);
    }

    private TrustStatementPartnerLinkDto deactivateTrustStatement(
        TrustStatementPartnerLink partnerLink,
        DeactivationRequestDto request
    ) {
        deactivateTrustStatementV2(partnerLink, request.getReason());

        var serializedJwt = trustRegistryService.getStatement(partnerLink.getId()).serialized();

        auditPublisher.deactivateTrustStatement(
            partnerLink.getId().toString(),
            auditBusinessPartnerId(partnerLink),
            partnerLink.getType().name(),
            0L, // partnerLink has no version field
            AuditMapper.toAuditJson(partnerLink),
            serializedJwt
        );
        return toTrustStatementPartnerLinkDto(partnerLink);
    }

    @NotNull
    private List<TrustStatementPartnerLink> deactivateAllStatementsOfTypeExcept(
        TrustStatementPartnerLinkType statementType,
        String reason,
        UUID partnerLinkId
    ) {
        var oldStatements = this.trustStatementPartnerLinkRepository.findAllByTypeAndStatus(statementType, ACTIVE)
            .stream()
            .filter(a -> a.getId().compareTo(partnerLinkId) != 0)
            .toList();
        log.debug("deactivating {} statements of type {}", oldStatements.size(), statementType);
        for (var activeStatement : oldStatements) {
            deactivateTrustStatement(activeStatement, new DeactivationRequestDto(reason));
        }
        return oldStatements;
    }

    private TrustStatementPartnerLinkDto findPartnerLinkById(UUID partnerLinkId) {
        var statement = trustStatementPartnerLinkRepository
            .findById(partnerLinkId)
            .orElseThrow(partnerLinkNotFound(partnerLinkId));
        return toTrustStatementPartnerLinkDto(statement);
    }

    private PartnerLinkIssuanceResult issueAndPublishTrustStatement(TrustStatementPartnerLink partnerLink) {
        // save first, since we need an id for validation and publication
        partnerLink = trustStatementPartnerLinkRepository.save(partnerLink);
        log.debug("issue and publish trust statement {} of type {}", partnerLink.getId(), partnerLink.getType());
        log.debug("{}", partnerLink.getDetails());
        trustStatementPartnerLinkValidator.validateSubmission(partnerLink);
        // 1/2: create vc from metadata at gov trust issuer
        var jwt = issueTrustStatement(partnerLink);
        // 2/2: publish vc to registry
        publishTrustStatement(jwt, partnerLink);
        partnerLink = trustStatementPartnerLinkRepository.saveAndFlush(partnerLink);

        auditPublisher.trustStatementPublished(
            partnerLink.getId().toString(),
            auditBusinessPartnerId(partnerLink),
            partnerLink.getType().name(),
            0L, // partnerLink has no version field
            AuditMapper.toAuditJson(partnerLink),
            jwt
        );
        return new PartnerLinkIssuanceResult(partnerLink, jwt);
    }

    private String issueTrustStatement(TrustStatementPartnerLink statement) {
        return switch (statement.getType()) {
            case TRUST_STATEMENT_IDENTITY_V2 -> jwtStatementService.generateIdentityTrustStatement(
                statement,
                statusListMetadataRepository
                    .findById(statement.getStatusListMetadataId())
                    .orElseThrow(IllegalStateException::new)
            );
            case TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2 -> jwtStatementService.generateProtectedVerificationAuthorizationTrustStatement(
                statement,
                statusListMetadataRepository
                    .findById(statement.getStatusListMetadataId())
                    .orElseThrow(IllegalStateException::new)
            );
            case TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2 -> jwtStatementService.generateProtectedIssuanceAuthorizationTrustStatement(
                statement,
                statusListMetadataRepository
                    .findById(statement.getStatusListMetadataId())
                    .orElseThrow(IllegalStateException::new)
            );
            case TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2 -> jwtStatementService.generateNonComplianceTrustListStatement(
                statement,
                statusListMetadataRepository
                    .findById(statement.getStatusListMetadataId())
                    .orElseThrow(IllegalStateException::new)
            );
            case TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2 -> jwtStatementService.generateProtectedIssuanceTrustListStatement(
                statement,
                statusListMetadataRepository
                    .findById(statement.getStatusListMetadataId())
                    .orElseThrow(IllegalStateException::new)
            );
            case PUBLIC_STATEMENT_VERIFICATION_QUERY_V2 -> jwtStatementService.generateVerificationQueryPublicStatement(
                statement
            );
            case STATEMENT_TOMBSTONE -> throw new IllegalStateException("A statement tombstone is never issued");
        };
    }

    private void publishTrustStatementV2(String jwt, TrustStatementPartnerLink partnerLink) {
        StatementTypeDto type = switch (partnerLink.getType()) {
            case STATEMENT_TOMBSTONE -> throw new IllegalStateException(
                "Statement tombstones cannot be issued by V2 standards."
            );
            case TRUST_STATEMENT_IDENTITY_V2 -> StatementTypeDto.TRUST_STATEMENT_IDENTITY_V2;
            case TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2 -> StatementTypeDto.TRUST_STATEMENT_VERIFICATION_AUTHORIZATION_V2;
            case TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2 -> StatementTypeDto.TRUST_STATEMENT_ISSUANCE_AUTHORIZATION_V2;
            case TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2 -> StatementTypeDto.TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2;
            case TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2 -> StatementTypeDto.TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2;
            case PUBLIC_STATEMENT_VERIFICATION_QUERY_V2 -> StatementTypeDto.PUBLIC_STATEMENT_VERIFICATION_QUERY_V2;
        };
        trustRegistryService.createStatement(type, partnerLink.getId(), jwt);
    }

    /**
     * Issues and publishes the trust statement to the trust registry, updates the entity with the relevant ids/status
     * DOES NOT validate the request.
     */
    private void publishTrustStatement(String jwt, TrustStatementPartnerLink partnerLink) {
        try {
            log.info("Publishing trust statement {}", partnerLink.getId());

            // 1/2: publish the trust statement vc to the trust registry
            switch (partnerLink.getType()) {
                case
                    TRUST_STATEMENT_IDENTITY_V2,
                    TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2,
                    TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2,
                    TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2,
                    TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2,
                    PUBLIC_STATEMENT_VERIFICATION_QUERY_V2 -> publishTrustStatementV2(jwt, partnerLink);
                case STATEMENT_TOMBSTONE -> throw new IllegalStateException("A statement tombstone is never published");
            }

            // 2/2: update the trust statement as issued and published
            partnerLink.persistReferencesAfterPublicationSucceeded(ACTIVE);
            log.info("Processing metadata trust statement {} done.", partnerLink.getId());
        } catch (Exception e) {
            throw new IllegalStateException(
                "Failed to issue and publish trust statement with id %s".formatted(partnerLink.getId()),
                e
            );
        }
    }

    @SuppressWarnings(
        {
            "java:S1172", // parameter "reason" is added for later implementation preparations
        }
    )
    private void deactivateTrustStatementV2(TrustStatementPartnerLink partnerLink, String reason) {
        switch (partnerLink.getType()) {
            case
                TRUST_STATEMENT_IDENTITY_V2,
                TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2,
                TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2,
                TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2,
                TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2,
                PUBLIC_STATEMENT_VERIFICATION_QUERY_V2 -> {
                /*Nothing to do*/
            }
            default -> throw new IllegalArgumentException(
                "Statements of type %s cannot be deactivated by this method.".formatted(partnerLink.getType())
            );
        }

        // 1/3: deactivate vc on trust registry side
        trustRegistryService.markAsNonActiveInStatuslist(partnerLink.getId());

        // 2/3: mark trust statement as inactive in management db
        partnerLink.markAsInactive();
        trustStatementPartnerLinkRepository.saveAndFlush(partnerLink);

        // 3/3: refresh statuslist if one is set
        if (partnerLink.getStatusListMetadataId() != null) {
            var statusListMetadata = statusListMetadataRepository
                .findById(partnerLink.getStatusListMetadataId())
                .orElseThrow(IllegalStateException::new);
            statusListDomainService.triggerPublication(statusListMetadata);
        }
    }

    private TrustStatementPartnerLinkDto toTrustStatementPartnerLinkDto(TrustStatementPartnerLink partnerLink) {
        TrustRegistryStatusDto trustRegistryStatus = switch (partnerLink.getType()) {
            case
                TRUST_STATEMENT_IDENTITY_V2,
                TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2,
                TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2,
                TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2,
                TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2,
                PUBLIC_STATEMENT_VERIFICATION_QUERY_V2 -> toTrustRegistryStatusDto(
                trustRegistryService.getStatement(partnerLink.getId())
            );
            case STATEMENT_TOMBSTONE -> null;
        };

        return TrustStatementMapper.toTrustStatementPartnerLinkDto(objectMapper, partnerLink, trustRegistryStatus);
    }

    public record VerificationQueryPublicationResult(TrustStatementPartnerLinkDto partnerLinkDto, String encodedVqps) {}

    private record PartnerLinkIssuanceResult(TrustStatementPartnerLink partnerLink, String encodedVc) {}
}
