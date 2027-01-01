package ch.admin.bj.swiyu.trust.management.modules.management.service;

import ch.admin.bj.swiyu.trust.client.core.business.internal.model.BusinessPartnerTypeDto;
import ch.admin.bj.swiyu.trust.client.core.business.internal.model.ProofOfPossessionStatusDto;
import ch.admin.bj.swiyu.trust.client.core.business.internal.model.TrustOnboardingSubmissionDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.*;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentity;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityRelevantInformationUpdate;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityStatus;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedVerificationAuthorization;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedVerificationField;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.experimental.UtilityClass;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@UtilityClass
public class BusinessPartnerIdentityMapper {

    private final List<String> businessPartnerIdentityAllowedSortFields = List.of(
        "createdAt",
        "createdBy",
        "updatedAt",
        "updatedBy"
    );

    public static BusinessPartnerIdentityDto toBusinessPartnerIdentityDto(
        BusinessPartnerIdentity businessPartnerIdentity
    ) {
        return new BusinessPartnerIdentityDto(
            businessPartnerIdentity.getId(),
            Map.copyOf(businessPartnerIdentity.getEntityName()),
            businessPartnerIdentity.getLastActivated(),
            businessPartnerIdentity.getUid(),
            businessPartnerIdentity.getIsRegisteredInCommercialRegister(),
            businessPartnerIdentity.getCorrespondingLanguage(),
            toBusinessPartnerIdentityStatusDto(businessPartnerIdentity.getStatus()),
            businessPartnerIdentity.getIsStateActor(),
            businessPartnerIdentity.getTrustedIdentifier(),
            businessPartnerIdentity.getValidUntil(),
            businessPartnerIdentity.getLastIssuanceAt(),
            businessPartnerIdentity.getVersion(),
            businessPartnerIdentity.getAudit().getLastModifiedAt(),
            businessPartnerIdentity.getAudit().getLastModifiedBy(),
            businessPartnerIdentity.getAudit().getCreatedAt(),
            businessPartnerIdentity.getAudit().getCreatedBy()
        );
    }

    public static BusinessPartnerIdentityRelevantInformationUpdate toRelevantInformationUpdate(
        TrustOnboardingSubmissionDto submission
    ) {
        // Renewal submissions do not carry UID, state actor or commercial-register verification; preserving
        // the existing BPI values prevents these verified properties from being cleared or reset.
        if (submission.getType() == TrustOnboardingSubmissionDto.TypeEnum.RENEWAL) {
            throw new IllegalArgumentException(
                "Failed to map relevant information update. A trust onboarding submission of type renewal can not have relevant information to be changed"
            );
        }
        return new BusinessPartnerIdentityRelevantInformationUpdate(
            Map.copyOf(submission.getName()),
            toUid(submission),
            Boolean.TRUE.equals(submission.getIsRegisteredInCommercialRegister()),
            toCorrespondingLanguage(submission),
            submission.getBusinessPartnerType() == BusinessPartnerTypeDto.GOVERNMENTAL_INSTITUTION,
            toTrustedIdentifier(submission)
        );
    }

    public static String toUid(TrustOnboardingSubmissionDto submission) {
        if (submission.getRegistryIds() == null) {
            return null;
        }
        return submission
            .getRegistryIds()
            .entrySet()
            .stream()
            .filter(entry -> "uid".equalsIgnoreCase(entry.getKey()))
            .map(Map.Entry::getValue)
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);
    }

    public static String toCorrespondingLanguage(TrustOnboardingSubmissionDto submission) {
        var contactPerson = submission.getContactPerson();
        if (contactPerson == null || contactPerson.getCorrespondingLanguage() == null) {
            return null;
        }
        return contactPerson.getCorrespondingLanguage().toString();
    }

    public static Set<String> toTrustedIdentifier(TrustOnboardingSubmissionDto submission) {
        return submission
            .getProofOfPossessions()
            .stream()
            .filter(pop -> pop.getStatus() == ProofOfPossessionStatusDto.VALID)
            .map(pop -> pop.getDid())
            .collect(Collectors.toSet());
    }

    public static @NotNull IdentityV2RequestDto toTrustStatementPartnerLinkIdentityV2RequestDto(
        String did,
        BusinessPartnerIdentity businessPartnerIdentity
    ) {
        return new IdentityV2RequestDto(
            businessPartnerIdentity.getId(),
            did,
            Instant.now(),
            Instant.now().plus(Duration.ofDays(365)),
            businessPartnerIdentity.getEntityName(),
            businessPartnerIdentity.getIsStateActor(),
            toRegistryIdDtoV2List(businessPartnerIdentity.getUid())
        );
    }

    public static List<IdentityV2RequestDto.RegistryIdDto> toRegistryIdDtoV2List(String uid) {
        if (uid == null) {
            return List.of();
        }
        return List.of(new IdentityV2RequestDto.RegistryIdDto("UID", uid));
    }

    public static Pageable mapBusinessPartnerIdentityPageableWithValidSortProperties(Pageable pageable) {
        // filter Pageable for invalid sort fields to not fail them silently
        pageable
            .getSort()
            .stream()
            .filter(c -> !businessPartnerIdentityAllowedSortFields.contains(c.getProperty()))
            .findFirst()
            .ifPresent(c -> {
                throw new IllegalArgumentException("Invalid pagination parameters");
            });

        // Map Pageable fields to actual DB entities
        var sort = pageable
            .getSort()
            .stream()
            .map(order -> {
                String property = order.getProperty();
                return switch (property) {
                    case "createdAt" -> new Sort.Order(order.getDirection(), "audit.createdAt");
                    case "createdBy" -> new Sort.Order(order.getDirection(), "audit.createdBy");
                    case "updatedAt" -> new Sort.Order(order.getDirection(), "audit.lastModifiedAt");
                    case "updatedBy" -> new Sort.Order(order.getDirection(), "audit.lastModifiedBy");
                    default -> order;
                };
            })
            .toList();
        if (pageable.isUnpaged()) {
            return Pageable.unpaged(Sort.by(sort));
        }
        // Copy Pageable details over as a Pageable is immutable
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(sort));
    }

    public static ProtectedVerificationField toProtectedVerificationField(
        @NotNull AuthorizableFieldDto authorizableFieldDto
    ) {
        return switch (authorizableFieldDto) {
            case AHV_NUMBER -> ProtectedVerificationField.AHV_NUMBER;
        };
    }

    public static ProtectedVerificationAuthorizationDto toProtectedVerificationAuthorizationDto(
        ProtectedVerificationAuthorization src
    ) {
        return new ProtectedVerificationAuthorizationDto(
            src.getId(),
            src.getBusinessPartnerIdentityId(),
            toProtectedVerificationFieldDto(src.getProtectedVerificationField()),
            src.getAudit().getLastModifiedAt(),
            src.getAudit().getLastModifiedBy(),
            src.getAudit().getCreatedAt(),
            src.getAudit().getCreatedBy()
        );
    }

    public static AuthorizableFieldDto toProtectedVerificationFieldDto(
        ProtectedVerificationField protectedVerificationField
    ) {
        return switch (protectedVerificationField) {
            case AHV_NUMBER -> AuthorizableFieldDto.AHV_NUMBER;
        };
    }

    public static ProtectedVerificationAuthorizationV2RequestDto.AuthorizableFieldDto toProtectedVerificationAuthorizationV2AuthorizedFieldDto(
        ProtectedVerificationField protectedVerificationField
    ) {
        return switch (protectedVerificationField) {
            case AHV_NUMBER -> ProtectedVerificationAuthorizationV2RequestDto.AuthorizableFieldDto.AHV_NUMBER;
        };
    }

    public static BusinessPartnerIdentityStatusDto toBusinessPartnerIdentityStatusDto(
        BusinessPartnerIdentityStatus status
    ) {
        return switch (status) {
            case ACTIVE -> BusinessPartnerIdentityStatusDto.ACTIVE;
            case DEACTIVATED -> BusinessPartnerIdentityStatusDto.DEACTIVATED;
            case SUSPENDED -> BusinessPartnerIdentityStatusDto.SUSPENDED;
        };
    }

    public static BusinessPartnerIdentityStatus toBusinessPartnerIdentityStatus(
        BusinessPartnerIdentityStatusDto status
    ) {
        return switch (status) {
            case ACTIVE -> BusinessPartnerIdentityStatus.ACTIVE;
            case DEACTIVATED -> BusinessPartnerIdentityStatus.DEACTIVATED;
            case SUSPENDED -> BusinessPartnerIdentityStatus.SUSPENDED;
        };
    }
}
