package ch.admin.bj.swiyu.trust.management.modules.management.service;

import ch.admin.bj.swiyu.trust.management.modules.management.api.DomainEventLogDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.DomainEventTypeDto;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent.DomainEventLog;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent.DomainEventType;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DomainEventMapper {

    public DomainEventLogDto toDomainEventLogDto(DomainEventLog source) {
        return new DomainEventLogDto(
            source.getTriggeredAt(),
            source.getTriggeredBy(),
            toDomainEventTypeDto(source.getEventType()),
            source.getPartnerNote(),
            source.getInternalNote(),
            source.getTrustedIdentifier()
        );
    }

    private static DomainEventTypeDto toDomainEventTypeDto(DomainEventType source) {
        return switch (source) {
            case BUSINESS_PARTNER_IDENTITY_ACTIVATED -> null;
            case BUSINESS_PARTNER_IDENTITY_DEACTIVATED -> null;
            case BUSINESS_PARTNER_IDENTITY_UPDATED -> null;
            case TRUST_ONBOARDING_SUBMISSION_RECEIVED -> DomainEventTypeDto.TRUST_ONBOARDING_SUBMISSION_RECEIVED;
            case TRUST_ONBOARDING_SUCCEEDED -> DomainEventTypeDto.TRUST_ONBOARDING_SUCCEEDED;
            case TRUST_ONBOARDING_REJECTED -> DomainEventTypeDto.TRUST_ONBOARDING_REJECTED;
            case TRUST_ONBOARDING_MORE_INFORMATION_REQUESTED -> DomainEventTypeDto.TRUST_ONBOARDING_MORE_INFORMATION_REQUESTED;
            case TRUST_ONBOARDING_RESUBMITTED -> DomainEventTypeDto.TRUST_ONBOARDING_RESUBMITTED;
            case TASK_NOTE_ADDED -> DomainEventTypeDto.TASK_NOTE_ADDED;
            case TASK_ASSIGNED -> DomainEventTypeDto.TASK_ASSIGNED;
            case TRUST_ADD_DID_SUBMISSION_RECEIVED -> DomainEventTypeDto.TRUST_ADD_DID_SUBMISSION_RECEIVED;
            case TRUST_ADD_DID_SUCCEEDED -> DomainEventTypeDto.TRUST_ADD_DID_SUCCEEDED;
            case TRUST_ADD_DID_REJECTED -> DomainEventTypeDto.TRUST_ADD_DID_REJECTED;
            case NON_COMPLIANT_ACTOR_ADDED -> DomainEventTypeDto.NON_COMPLIANT_ACTOR_ADDED;
            case NON_COMPLIANT_ACTOR_REMOVED -> DomainEventTypeDto.NON_COMPLIANT_ACTOR_REMOVED;
            case PROTECTED_ISSUANCE_ENTRY_ADDED -> DomainEventTypeDto.PROTECTED_ISSUANCE_ENTRY_ADDED;
            case PROTECTED_ISSUANCE_ENTRY_REMOVED -> DomainEventTypeDto.PROTECTED_ISSUANCE_ENTRY_REMOVED;
            case PROTECTED_VERIFICATION_AUTHORIZATION_ADDED -> DomainEventTypeDto.PROTECTED_VERIFICATION_AUTHORIZATION_ADDED;
            case PROTECTED_VERIFICATION_AUTHORIZATION_REMOVED -> DomainEventTypeDto.PROTECTED_VERIFICATION_AUTHORIZATION_REMOVED;
            case PROTECTED_ISSUANCE_AUTHORIZATION_ADDED -> DomainEventTypeDto.PROTECTED_ISSUANCE_AUTHORIZATION_ADDED;
            case PROTECTED_ISSUANCE_AUTHORIZATION_REMOVED -> DomainEventTypeDto.PROTECTED_ISSUANCE_AUTHORIZATION_REMOVED;
            case PROTECTED_VERIFICATION_REQUEST_RECEIVED -> DomainEventTypeDto.PROTECTED_VERIFICATION_REQUEST_RECEIVED;
            case PROTECTED_VERIFICATION_REQUEST_APPROVED -> DomainEventTypeDto.PROTECTED_VERIFICATION_REQUEST_APPROVED;
            case PROTECTED_VERIFICATION_REQUEST_REJECTED -> DomainEventTypeDto.PROTECTED_VERIFICATION_REQUEST_REJECTED;
            case BUSINESS_PARTNER_DELETE_REQUESTED -> DomainEventTypeDto.BUSINESS_PARTNER_DELETE_REQUESTED;
            case BUSINESS_PARTNER_DELETE_ACCEPTED -> DomainEventTypeDto.BUSINESS_PARTNER_DELETE_ACCEPTED;
            case BUSINESS_PARTNER_DELETE_REJECTED -> DomainEventTypeDto.BUSINESS_PARTNER_DELETE_REJECTED;
            case TRUSTED_IDENTIFIER_REMOVED -> DomainEventTypeDto.TRUSTED_IDENTIFIER_REMOVED;
        };
    }
}
