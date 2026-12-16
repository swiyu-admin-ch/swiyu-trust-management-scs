package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static ch.admin.bj.swiyu.trust.management.modules.common.date.DateTimeHelper.today;
import static ch.admin.bj.swiyu.trust.management.modules.common.persistence.TransactionManagerNames.MANAGEMENT_TRANSACTION_MANAGER;
import static ch.admin.bj.swiyu.trust.management.modules.common.security.SecurityContextSupport.getCurrentUserFullName;
import static ch.admin.bj.swiyu.trust.management.modules.management.domain.details.TrustStatementPartnerLinkType.*;
import static ch.admin.bj.swiyu.trust.management.modules.management.service.BusinessPartnerIdentityMapper.*;
import static ch.admin.bj.swiyu.trust.management.modules.management.service.ProtectedVerificationAuthorizationMapper.mapPageableWithValidSortProperties;

import ch.admin.bj.swiyu.trust.client.core.business.internal.model.BusinessPartnerTypeDto;
import ch.admin.bj.swiyu.trust.client.core.business.internal.model.TrustOnboardingSubmissionDto;
import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditMapper;
import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditPublisher;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.BusinessPartnerIdentityNotActiveException;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.trust.management.modules.management.api.*;
import ch.admin.bj.swiyu.trust.management.modules.management.config.statements.DefaultStatementProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.*;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.ProtectedVerificationAuthorizationV2Details;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.TrustStatementPartnerLinkType;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.event.TiBusinessPartnerIdentityActivatedEventBuilder;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.event.TiBusinessPartnerIdentityDeactivatedEventBuilder;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.event.TiBusinessPartnerIdentityUpdatedEventBuilder;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.publisher.OutboxEventPublisher;
import com.querydsl.core.BooleanBuilder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.Period;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessPartnerIdentityService {

    /**
     * The statement types {@link #issueTrustStatements} issues for every trusted DID.
     */
    private static final List<TrustStatementPartnerLinkType> TYPES_ISSUED_FOR_TRUSTED_IDENTIFIER = List.of(
        TRUST_STATEMENT_IDENTITY_V2,
        TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2,
        TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2
    );

    private final BusinessPartnerIdentityDomainService businessPartnerIdentityDomainService;
    private final BusinessPartnerIdentityRepository businessPartnerIdentityRepository;
    private final DefaultStatementProperties defaultStatementProperties;
    private final DomainEventService domainEventService;
    private final OutboxEventPublisher outboxEventPublisher;
    private final ProtectedVerificationAuthorizationRepository protectedVerificationAuthorizationRepository;
    private final TrustStatementPartnerLinkRepository partnerLinkRepository;
    private final TrustStatementService trustStatementService;
    private final ProtectedIssuanceAuthorizationRepository protectedIssuanceAuthorizationRepository;
    private final ProtectedIssuanceEntryRepository protectedIssuanceEntryRepository;
    private final AuditPublisher auditPublisher;

    private static Supplier<ResourceNotFoundException> businessPartnerIdentityNotFound(UUID id) {
        return () -> new ResourceNotFoundException("No business partner identity found for id %s".formatted(id));
    }

    private static Supplier<ResourceNotFoundException> businessPartnerIdentityNotFound() {
        return () -> new ResourceNotFoundException("No matching business partner identity found");
    }

    private static Supplier<ResourceNotFoundException> protectedVerificationAuthorizationNotFound(UUID id) {
        return () ->
            new ResourceNotFoundException("Protected Verification Authorization found for id %s".formatted(id));
    }

    /**
     * Whether a {@link BusinessPartnerIdentity} exists for the partner at all, regardless of its status - an
     * authorization can be added even for an untrusted (non-ACTIVE) BPI, but not if no BPI exists.
     */
    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public boolean businessPartnerIdentityExists(UUID businessPartnerId) {
        return businessPartnerIdentityRepository.existsById(businessPartnerId);
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public long count() {
        return businessPartnerIdentityRepository.count();
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public long countByStatus(BusinessPartnerIdentityStatusDto status) {
        return businessPartnerIdentityRepository.countByStatus(toBusinessPartnerIdentityStatus(status));
    }

    public void activate(UUID businessPartnerId) {
        var bpi = businessPartnerIdentityDomainService.activate(businessPartnerId);
        var event = TiBusinessPartnerIdentityActivatedEventBuilder.create().businessPartnerIdentity(bpi).build();

        outboxEventPublisher.publishBusinessPartnerIdentityActivatedEvent(event);
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void deactivate(UUID businessPartnerId) {
        var bpi = businessPartnerIdentityDomainService.deactivate(businessPartnerId);

        var event = TiBusinessPartnerIdentityDeactivatedEventBuilder.create().businessPartnerIdentity(bpi).build();
        outboxEventPublisher.publishBusinessPartnerIdentityDeactivatedEvent(event);
    }

    /**
     * Removes the trust of one DID of a business partner: its identity, protected verification and protected issuance
     * trust statements are revoked right away, and the DID is no longer issued since it is no longer a trusted
     * identifier. Nothing prevents it from becoming trusted again: an approved trust onboarding or add-DID submission
     * that contains it adds it back. The DID stays in the Base Registry. With its last trusted DID the identity is
     * deactivated.
     *
     * @throws ResourceNotFoundException if no identity exists for the partner
     * @throws IllegalArgumentException  if the DID is not a trusted identifier of the partner
     */
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void untrustIdentifier(UUID businessPartnerId, String identifier, String triggeredBy) {
        var bpi = businessPartnerIdentityRepository
            .findById(businessPartnerId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerId));

        var deactivated = bpi.untrustIdentifier(identifier);
        // flushed first: a concurrent change fails on the version check before the registry is touched
        var saved = businessPartnerIdentityRepository.saveAndFlush(bpi);
        revokeTrustStatementsOfIdentifier(saved.getId(), identifier, triggeredBy);
        publishUntrustEvents(saved, deactivated);
    }

    /**
     * Removes the trust of all DIDs of a business partner, see {@link #untrustIdentifier}. Afterward the identity is
     * deactivated; its protected verification and protected issuance authorizations stay stored.
     *
     * @throws ResourceNotFoundException if no identity exists for the partner
     * @throws IllegalArgumentException  if the partner has no trusted DID
     */
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void untrustAllIdentifiers(UUID businessPartnerId, String triggeredBy) {
        var bpi = businessPartnerIdentityRepository
            .findById(businessPartnerId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerId));

        // without trusted DIDs the identity is deactivated: deactivated by this call only if it was active before
        var deactivated = bpi.isActive();
        var untrusted = bpi.untrustAllIdentifiers();
        // flushed first: a concurrent change fails on the version check before the registry is touched
        var saved = businessPartnerIdentityRepository.saveAndFlush(bpi);
        for (var identifier : untrusted) {
            revokeTrustStatementsOfIdentifier(saved.getId(), identifier, triggeredBy);
        }
        publishUntrustEvents(saved, deactivated);
    }

    /**
     * Revokes the active statements issued for a DID of the partner and writes the history entry. Statements created
     * before {@code partner_id} was introduced have no partner reference, so those of the DID are revoked as well.
     */
    private void revokeTrustStatementsOfIdentifier(UUID businessPartnerId, String identifier, String triggeredBy) {
        var activeLinks = partnerLinkRepository.findAllBySubjectAndTypeInAndStatus(
            identifier,
            TYPES_ISSUED_FOR_TRUSTED_IDENTIFIER,
            TrustStatementPartnerLinkStatus.ACTIVE
        );
        for (var link : activeLinks) {
            if (link.getPartnerId() == null || link.getPartnerId().equals(businessPartnerId)) {
                trustStatementService.deactivateTrustStatement(
                    link.getId(),
                    new DeactivationRequestDto("Trusted identifier removed")
                );
            }
        }
        domainEventService.trustedIdentifierRemoved(businessPartnerId, identifier, triggeredBy);
    }

    /**
     * The updated event carries the remaining trusted DIDs (and the status) to the core business service; it never
     * revokes anything, which is why the statements are revoked synchronously before. When the identity loses its
     * trust status with its last DID the deactivated event follows, like for any other loss of the trust status; an
     * identity that was already deactivated gets no second one.
     */
    private void publishUntrustEvents(BusinessPartnerIdentity bpi, boolean deactivated) {
        outboxEventPublisher.publishBusinessPartnerIdentityUpdatedEvent(
            TiBusinessPartnerIdentityUpdatedEventBuilder.create().businessPartnerIdentity(bpi).build()
        );
        if (deactivated) {
            outboxEventPublisher.publishBusinessPartnerIdentityDeactivatedEvent(
                TiBusinessPartnerIdentityDeactivatedEventBuilder.create().businessPartnerIdentity(bpi).build()
            );
        }
    }

    /**
     * All active identities whose validity has run out. Keeps the midnight-aligned {@code today()} that
     * {@code activate} sets validUntil from, and only loosens the comparison to LessThanEqual - with the previous
     * Before an identity expiring today was skipped until the next run.
     */
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public List<UUID> findAllBusinessPartnerIdentityIdsToDeactivate() {
        return businessPartnerIdentityRepository
            .findAllByStatusAndValidUntilLessThanEqual(BusinessPartnerIdentityStatus.ACTIVE, today().toInstant())
            .stream()
            .map(BusinessPartnerIdentity::getId)
            .toList();
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void addTrustedIdentifiers(UUID businessPartnerId, Set<String> trustedIdentifiers) {
        var bpi = businessPartnerIdentityRepository
            .findById(businessPartnerId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerId));
        bpi.getTrustedIdentifier().addAll(trustedIdentifiers);
        businessPartnerIdentityRepository.save(bpi);
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void deactivateTrustStatements(UUID businessPartnerId, String reason) {
        var bpi = businessPartnerIdentityRepository
            .findById(businessPartnerId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerId));

        List<TrustStatementPartnerLink> partnerLinks = partnerLinkRepository.findAllByPartnerIdAndStatus(
            bpi.getId(),
            TrustStatementPartnerLinkStatus.ACTIVE
        );

        for (var partnerLink : partnerLinks) {
            var req = new DeactivationRequestDto(reason);
            trustStatementService.deactivateTrustStatement(partnerLink.getId(), req);
        }
    }

    @Transactional(
        transactionManager = MANAGEMENT_TRANSACTION_MANAGER,
        noRollbackFor = BusinessPartnerIdentityNotActiveException.class
    )
    public void issueTrustStatements(UUID businessPartnerId) {
        var bpi = businessPartnerIdentityRepository
            .findById(businessPartnerId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerId));

        if (!bpi.isActive()) {
            throw new BusinessPartnerIdentityNotActiveException(
                "Business partner identity for id '%s' is not active".formatted(businessPartnerId)
            );
        }

        log.debug(
            "Issuing trust statements for business partner identity: {}, trustedIdentifier ({}): {} ",
            businessPartnerId,
            bpi.getTrustedIdentifier().size(),
            bpi.getTrustedIdentifier()
        );
        issueAllIdTSForTrustedIdentifiers(bpi);
        issueAllPvaTSForTrustedIdentifiers(bpi);
        issueAllPiaTSForTrustedIdentifiers(bpi);

        bpi.updateLastIssuance();
        businessPartnerIdentityRepository.save(bpi);
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void renewTrustStatements(UUID businessPartnerId) {
        var bpi = businessPartnerIdentityRepository
            .findById(businessPartnerId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerId));

        if (!bpi.isActive()) {
            throw new BusinessPartnerIdentityNotActiveException(
                "Business partner identity for id '%s' is not active".formatted(businessPartnerId)
            );
        }

        outboxEventPublisher.publishBusinessPartnerIdentityUpdatedEvent(
            TiBusinessPartnerIdentityUpdatedEventBuilder.create().businessPartnerIdentity(bpi).build()
        );
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public List<UUID> findAllBusinessPartnerIdentityIdsWithTrustStatementToRenew() {
        var lastIssuanceLimit = today().minus(defaultStatementProperties.refreshPeriod()).toInstant();
        return businessPartnerIdentityRepository
            .findAllByStatusAndLastIssuanceAtLessThanEqual(BusinessPartnerIdentityStatus.ACTIVE, lastIssuanceLimit)
            .stream()
            .map(BusinessPartnerIdentity::getId)
            .toList();
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public Page<BusinessPartnerIdentityDto> getBusinessPartnerIdentities(
        BusinessPartnerIdentityFilterDto filters,
        Pageable pageable
    ) {
        var q = QBusinessPartnerIdentity.businessPartnerIdentity;
        var where = new BooleanBuilder();
        if (filters.lastModifiedBy() != null) {
            where.and(q.audit.lastModifiedBy.like(filters.lastModifiedBy()));
        }
        if (filters.createdBy() != null) {
            where.and(q.audit.createdBy.like(filters.createdBy()));
        }
        return businessPartnerIdentityRepository
            .findAll(where, mapBusinessPartnerIdentityPageableWithValidSortProperties(pageable))
            .map(BusinessPartnerIdentityMapper::toBusinessPartnerIdentityDto);
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public BusinessPartnerIdentity getBusinessPartnerIdentity(@Valid @NotNull UUID businessPartnerIdentityId) {
        return businessPartnerIdentityRepository
            .findById(businessPartnerIdentityId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerIdentityId));
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public UUID handleTrustOnboardingApproval(TrustOnboardingSubmissionDto submission) {
        BusinessPartnerIdentity bpi;
        var bpiOpt = businessPartnerIdentityRepository.findById(submission.getPartnerId());
        log.debug(
            "Handling approval for submission %s of type %s for partner %s".formatted(
                submission.getId(),
                submission.getType().toString(),
                submission.getPartnerId()
            )
        );
        switch (submission.getType()) {
            case REGISTRATION -> {
                if (bpiOpt.isEmpty()) {
                    bpi = new BusinessPartnerIdentity(
                        submission.getPartnerId(),
                        submission.getName(),
                        null,
                        toUid(submission),
                        Boolean.TRUE.equals(submission.getIsRegisteredInCommercialRegister()),
                        toCorrespondingLanguage(submission),
                        BusinessPartnerIdentityStatus.DEACTIVATED,
                        submission.getBusinessPartnerType() == BusinessPartnerTypeDto.GOVERNMENTAL_INSTITUTION,
                        null,
                        null,
                        toTrustedIdentifier(submission)
                    );
                    return businessPartnerIdentityRepository.save(bpi).getId();
                } else {
                    bpi = validatePartnerExists(submission, bpiOpt);
                    bpi.applyRelevantInformationUpdate(toRelevantInformationUpdate(submission));
                    return businessPartnerIdentityRepository.save(bpi).getId();
                }
            }
            case PROFILE_CHANGE_MANDATORY, PROFILE_CHANGE_VOLUNTARY -> {
                bpi = validatePartnerExists(submission, bpiOpt);
                bpi.applyRelevantInformationUpdate(toRelevantInformationUpdate(submission));
                return businessPartnerIdentityRepository.save(bpi).getId();
            }
            case RENEWAL -> {
                // renewal should not update any relevant information. just validate that the partner exists
                return validatePartnerExists(submission, bpiOpt).getId();
            }
            default -> throw new IllegalStateException("Unexpected value: " + submission.getType());
        }
    }

    private static BusinessPartnerIdentity validatePartnerExists(
        TrustOnboardingSubmissionDto submission,
        Optional<BusinessPartnerIdentity> bpi
    ) {
        if (bpi.isEmpty()) {
            throw new IllegalStateException(
                "Business partner identity for id '%s' must exist for a %s state change".formatted(
                    submission.getPartnerId(),
                    submission.getType()
                )
            );
        }
        return bpi.get();
    }

    /**
     * A rejected voluntary profile change changes nothing. A rejected mandatory profile change or renewal costs the
     * trust status only at the original expiry date, which the expiry job handles - not here.
     */
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void handleTrustOnboardingRejection(TrustOnboardingSubmissionDto submission) {
        switch (submission.getType()) {
            case REGISTRATION, PROFILE_CHANGE_VOLUNTARY -> log.debug(
                "Business partner identity {} remains unchanged on rejected {} submission",
                submission.getPartnerId(),
                submission.getType()
            );
            case PROFILE_CHANGE_MANDATORY, RENEWAL -> log.info(
                "Business partner identity {} keeps its validity until {} although trust onboarding submission {} of type {} was rejected - it loses the trust status at its original expiry date, not on rejection",
                submission.getPartnerId(),
                businessPartnerIdentityRepository
                    .findById(submission.getPartnerId())
                    .map(BusinessPartnerIdentity::getValidUntil)
                    .orElse(null),
                submission.getId(),
                submission.getType()
            );
            default -> throw new IllegalStateException("Unexpected value: " + submission.getType());
        }
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public BusinessPartnerIdentityDto getBusinessPartnerIdentityDto(@Valid @NotNull UUID businessPartnerIdentityId) {
        var businessPartnerIdentity = businessPartnerIdentityRepository
            .findById(businessPartnerIdentityId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerIdentityId));
        return toBusinessPartnerIdentityDto(businessPartnerIdentity);
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void sync(UUID businessPartnerIdentityId) {
        var bpi = businessPartnerIdentityRepository
            .findById(businessPartnerIdentityId)
            .orElseThrow(businessPartnerIdentityNotFound(businessPartnerIdentityId));
        log.debug("Invoking Sync / BusinessPartnerIdentityUpdatedEvent for {}", businessPartnerIdentityId);
        outboxEventPublisher.publishBusinessPartnerIdentityUpdatedEvent(
            TiBusinessPartnerIdentityUpdatedEventBuilder.create().businessPartnerIdentity(bpi).build()
        );
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void syncAll() {
        var bpis = businessPartnerIdentityRepository.findAll();

        for (var bpi : bpis) {
            log.debug("Invoking Sync All / BusinessPartnerIdentityUpdatedEvent for {}", bpi.getId());
            outboxEventPublisher.publishBusinessPartnerIdentityUpdatedEvent(
                TiBusinessPartnerIdentityUpdatedEventBuilder.create().businessPartnerIdentity(bpi).build()
            );
        }
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public Page<ProtectedVerificationAuthorizationDto> getProtectedVerificationAuthorizationsPaged(
        ProtectedVerificationAuthorizationFilterDto filters,
        Pageable pageable
    ) {
        var q = QProtectedVerificationAuthorization.protectedVerificationAuthorization;
        var where = new BooleanBuilder();
        if (filters.businessPartnerIdentityId() != null) {
            where.and(q.businessPartnerIdentityId.eq(filters.businessPartnerIdentityId()));
        }
        if (filters.createdBy() != null) {
            where.and(q.audit.createdBy.like(filters.createdBy()));
        }
        if (filters.lastModifiedBy() != null) {
            where.and(q.audit.lastModifiedBy.like(filters.lastModifiedBy()));
        }
        return protectedVerificationAuthorizationRepository
            .findAll(where, mapPageableWithValidSortProperties(pageable))
            .map(BusinessPartnerIdentityMapper::toProtectedVerificationAuthorizationDto);
    }

    @Transactional(readOnly = true, transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public ProtectedVerificationAuthorizationDto getProtectedVerificationAuthorizationDto(
        @Valid @NotNull UUID protectedVerificationAuthorizationId
    ) {
        var pva = protectedVerificationAuthorizationRepository
            .findById(protectedVerificationAuthorizationId)
            .orElseThrow(protectedVerificationAuthorizationNotFound(protectedVerificationAuthorizationId));
        return toProtectedVerificationAuthorizationDto(pva);
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    @SuppressWarnings("java:S6809") // bypass SonarQube Method with Spring proxy should not be called via "this"
    public ProtectedVerificationAuthorizationDto addProtectedVerificationAuthorization(
        @Valid @NotNull ProtectedVerificationAuthorizationRequestDto request
    ) {
        var field = toProtectedVerificationField(request.protectedField());

        // Uniqueness is enforced at the DB level (unique DID), but we also check here to provide a
        // friendly 400 error instead of a low-level constraint violation.
        var existingEntry =
            protectedVerificationAuthorizationRepository.findAllByBusinessPartnerIdentityIdAndProtectedVerificationField(
                request.businessPartnerIdentityId(),
                field
            );
        if (!existingEntry.isEmpty()) {
            throw new IllegalArgumentException(
                "Validation failed: protected verification authorization already exists for field '%s' and business partner identity id '%s'.".formatted(
                    field,
                    request.businessPartnerIdentityId()
                )
            );
        }

        var bpi = getBusinessPartnerIdentity(request.businessPartnerIdentityId());

        var pva = protectedVerificationAuthorizationRepository.save(
            new ProtectedVerificationAuthorization(UUID.randomUUID(), bpi.getId(), field)
        );

        this.domainEventService.protectedVerificationAuthorizationAdded(
            pva.getId(),
            bpi.getId(),
            getCurrentUserFullName()
        );

        outboxEventPublisher.publishBusinessPartnerIdentityUpdatedEvent(
            TiBusinessPartnerIdentityUpdatedEventBuilder.create().businessPartnerIdentity(bpi).build()
        );

        return toProtectedVerificationAuthorizationDto(pva);
    }

    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    @SuppressWarnings("java:S6809") // bypass SonarQube Method with Spring proxy should not be called via "this"
    public void removeProtectedVerificationAuthorization(@Valid @NotNull UUID protectedVerificationAuthorizationId) {
        var pva = protectedVerificationAuthorizationRepository
            .findById(protectedVerificationAuthorizationId)
            .orElseThrow(protectedVerificationAuthorizationNotFound(protectedVerificationAuthorizationId));
        var bpi = getBusinessPartnerIdentity(pva.getBusinessPartnerIdentityId());

        // The updated event below only issues, so the statements of the removed authorization are revoked here.
        // They carry no reference to the authorization: they are found by partner, type and authorized field.
        var authorizedField = toAuthorizableField(pva.getProtectedVerificationField());
        partnerLinkRepository
            .findAllByPartnerIdAndTypeAndStatus(
                bpi.getId(),
                TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2,
                TrustStatementPartnerLinkStatus.ACTIVE
            )
            .stream()
            .filter(
                link ->
                    link.getDetails() instanceof ProtectedVerificationAuthorizationV2Details details &&
                    details.getAuthorizedFields().contains(authorizedField)
            )
            .forEach(link ->
                trustStatementService.deactivateTrustStatement(
                    link.getId(),
                    new DeactivationRequestDto("ProtectedVerificationAuthorization removed")
                )
            );

        protectedVerificationAuthorizationRepository.delete(pva);
        domainEventService.protectedVerificationAuthorizationRemoved(
            pva.getId(),
            bpi.getId(),
            getCurrentUserFullName()
        );

        outboxEventPublisher.publishBusinessPartnerIdentityUpdatedEvent(
            TiBusinessPartnerIdentityUpdatedEventBuilder.create().businessPartnerIdentity(bpi).build()
        );
    }

    @NotNull
    public BusinessPartnerIdentityDto getBusinessPartnerIdentityByTrustedIdentifier(String identifier) {
        var businessPartnerIdentity = businessPartnerIdentityRepository
            .findByTrustedIdentifier(identifier)
            .orElseThrow(businessPartnerIdentityNotFound());
        return toBusinessPartnerIdentityDto(businessPartnerIdentity);
    }

    private static ProtectedVerificationAuthorizationV2Details.AuthorizableField toAuthorizableField(
        ProtectedVerificationField field
    ) {
        return switch (field) {
            case AHV_NUMBER -> ProtectedVerificationAuthorizationV2Details.AuthorizableField.AHV_NUMBER;
        };
    }

    private void issueAllIdTSForTrustedIdentifiers(BusinessPartnerIdentity bpi) {
        for (var trustedDid : bpi.getTrustedIdentifier()) {
            var statementValidUntil = calculateValidUntilForStatement(
                bpi.getValidUntil(),
                defaultStatementProperties.timeToLive()
            );

            var reqV2 = new IdentityV2RequestDto(
                bpi.getId(),
                trustedDid,
                Instant.now(),
                statementValidUntil,
                bpi.getEntityName(),
                bpi.getIsStateActor(),
                toRegistryIdDtoV2List(bpi.getUid())
            );
            trustStatementService.issueAndPublishIdentityV2TrustStatement(reqV2);
        }
    }

    private void issueAllPvaTSForTrustedIdentifiers(BusinessPartnerIdentity bpi) {
        var pvas = protectedVerificationAuthorizationRepository.findAllByBusinessPartnerIdentityId(bpi.getId());

        for (var trustedDid : bpi.getTrustedIdentifier()) {
            var statementValidUntil = calculateValidUntilForStatement(
                bpi.getValidUntil(),
                defaultStatementProperties.timeToLive()
            );

            for (var pva : pvas) {
                var req = new ProtectedVerificationAuthorizationV2RequestDto(
                    bpi.getId(),
                    trustedDid,
                    Instant.now(),
                    statementValidUntil,
                    List.of(
                        toProtectedVerificationAuthorizationV2AuthorizedFieldDto(pva.getProtectedVerificationField())
                    )
                );
                trustStatementService.issueAndPublishProtectedVerificationAuthorizationV2TrustStatement(req);
            }
        }
    }

    private Instant calculateValidUntilFromNow(Period statementValidity) {
        return ZonedDateTime.now().plus(statementValidity).toInstant();
    }

    private Instant calculateValidUntilForStatement(Instant bpiValidUntil, Period statementValidity) {
        var statementValidUntil = calculateValidUntilFromNow(statementValidity);
        return statementValidUntil.isBefore(bpiValidUntil) ? statementValidUntil : bpiValidUntil;
    }

    private void issueAllPiaTSForTrustedIdentifiers(BusinessPartnerIdentity bpi) {
        var authorizations = protectedIssuanceAuthorizationRepository.findAllByBusinessPartnerIdentityId(bpi.getId());
        if (authorizations.isEmpty()) {
            return;
        }

        var statementValidUntil = calculateValidUntilForStatement(
            bpi.getValidUntil(),
            defaultStatementProperties.timeToLive()
        );

        for (var authorization : authorizations) {
            var entry = protectedIssuanceEntryRepository
                .findById(authorization.getProtectedIssuanceEntryId())
                .orElseThrow(() ->
                    new IllegalStateException(
                        "No ProtectedIssuanceEntry found for id %s".formatted(
                            authorization.getProtectedIssuanceEntryId()
                        )
                    )
                );

            var canIssue = new ProtectedIssuanceAuthorizationV2RequestDto.ProtectedIssuanceAuthorizationDto(
                entry.getVct(),
                entry.getName(),
                authorization.getReason()
            );
            for (var trustedDid : bpi.getTrustedIdentifier()) {
                var req = new ProtectedIssuanceAuthorizationV2RequestDto(
                    bpi.getId(),
                    trustedDid,
                    Instant.now(),
                    statementValidUntil,
                    canIssue
                );
                trustStatementService.issueAndPublishProtectedIssuanceAuthorizationV2TrustStatement(
                    req,
                    authorization.getId()
                );
            }
        }
    }

    /**
     * Deletes the identity of a hard-deleted business partner and everything that points at it: its protected
     * verification authorizations and then the identity itself, the last aggregate of the offboarding. The audit
     * record carrying the identity data is written in the same transaction before the row disappears; the WORM audit
     * trail is what keeps the data. Idempotent.
     */
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    public void hardDeleteByPartnerId(UUID partnerId) {
        protectedVerificationAuthorizationRepository.deleteByBusinessPartnerIdentityId(partnerId);
        businessPartnerIdentityRepository
            .findById(partnerId)
            .ifPresent(businessPartnerIdentity -> {
                auditPublisher.businessPartnerIdentityDeleted(
                    partnerId.toString(),
                    businessPartnerIdentity.getVersion(),
                    AuditMapper.toAuditJson(businessPartnerIdentity)
                );
                businessPartnerIdentityRepository.delete(businessPartnerIdentity);
            });
    }
}
