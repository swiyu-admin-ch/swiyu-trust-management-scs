package ch.admin.bj.swiyu.trust.management.modules.dataimport.service;

import ch.admin.bj.swiyu.trust.management.modules.dataimport.domain.DemoData;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentity;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityStatus;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedVerificationAuthorization;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedVerificationField;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.task.ProtectedVerificationRequestTask;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.task.TaskStatus;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.task.TrustOnboardingTask;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;
import lombok.experimental.UtilityClass;

@SuppressWarnings({ "java:S1854" })
@UtilityClass
public class DemoDataMapper {

    public static TrustOnboardingTask toTrustOnboardingTask(
        DemoData.DemoBusinessPartner bp,
        DemoData.DemoBusinessPartner.DemoTrustOnboarding onboarding
    ) {
        return switch (onboarding.submissionType()) {
            case REGISTRATION -> TrustOnboardingTask.createRegistrationTask(
                onboarding.task().id(),
                bp.id(),
                bp.names(),
                onboarding.submissionId(),
                onboarding.task().dueAt(),
                onboarding.task().submittedAt()
            );
            case PROFILE_CHANGE_MANDATORY, PROFILE_CHANGE_VOLUNTARY -> TrustOnboardingTask.createProfileChangeTask(
                onboarding.task().id(),
                bp.id(),
                bp.names(),
                onboarding.submissionId(),
                onboarding.task().dueAt(),
                onboarding.task().submittedAt()
            );
            case RENEWAL -> TrustOnboardingTask.createRenewalTask(
                onboarding.task().id(),
                bp.id(),
                bp.names(),
                onboarding.submissionId(),
                onboarding.task().dueAt(),
                onboarding.task().submittedAt()
            );
        };
    }

    public static ProtectedVerificationRequestTask toProtectedVerificationRequestTask(
        DemoData.DemoBusinessPartner bp,
        DemoData.DemoBusinessPartner.DemoProtectedVerificationSubmission submission
    ) {
        return new ProtectedVerificationRequestTask(
            bp.id(),
            bp.names(),
            submission.submissionId(),
            submission.task().dueAt(),
            submission.task().submittedAt()
        );
    }

    /**
     * Takes the expiry date from the demo data: computing it as lastActivated plus three years silently overrode the
     * 30-day expiry the re-verification demo partners ask for. lastActivated still feeds lastIssuanceAt.
     */
    public static BusinessPartnerIdentity toBusinessPartnerIdentity(DemoData.DemoBusinessPartner bp) {
        var lastActivated = Instant.now().minus(10, ChronoUnit.DAYS);
        return new BusinessPartnerIdentity(
            bp.id(),
            bp.names(),
            lastActivated,
            bp.uid(),
            bp.uid() != null,
            bp.contact() == null ? "de" : bp.contact().correspondingLanguage().toString(),
            DemoDataMapper.toBusinessPartnerIdentityStatus(bp.bpi().status()),
            bp.type() == DemoData.DemoBusinessPartner.DemoBusinessPartnerType.GOVERNMENTAL_INSTITUTION,
            bp.bpi().validUntil(),
            lastActivated,
            bp.identifiers().stream().map(DemoData.DemoBusinessPartner.DemoIdentifier::did).collect(Collectors.toSet())
        );
    }

    public static ProtectedVerificationAuthorization toProtectedVerificationAuthorization(
        DemoData.@NotNull DemoBusinessPartner bp,
        DemoData.DemoBusinessPartner.DemoBusinessPartnerIdentity.DemoProtectedVerificationAuthorization demoPva
    ) {
        return new ProtectedVerificationAuthorization(
            demoPva.id(),
            bp.id(),
            DemoDataMapper.toProtectedVerificationField(demoPva.field())
        );
    }

    public static TaskStatus toTaskStatus(
        DemoData.DemoBusinessPartner.DemoTrustOnboarding.DemoTrustOnboardingTask.@NotNull DemoTrustTaskStatus status
    ) {
        return switch (status) {
            case INFORMATION_REQUESTED -> TaskStatus.INFORMATION_REQUESTED;
            case OPENED -> TaskStatus.OPENED;
            case ACCEPTED -> TaskStatus.ACCEPTED;
            case REJECTED -> TaskStatus.REJECTED;
            case RESUBMITTED -> TaskStatus.RESUBMITTED;
        };
    }

    private static ProtectedVerificationField toProtectedVerificationField(
        DemoData.DemoBusinessPartner.DemoBusinessPartnerIdentity.DemoProtectedVerificationAuthorization.DemoProtectedVerificationField field
    ) {
        return switch (field) {
            case AHV_NUMBER -> ProtectedVerificationField.AHV_NUMBER;
        };
    }

    private static @NotNull BusinessPartnerIdentityStatus toBusinessPartnerIdentityStatus(
        @NotNull DemoData.DemoBusinessPartner.DemoBusinessPartnerIdentity.DemoBusinessPartnerIdentityStatus status
    ) {
        return switch (status) {
            case ACTIVE -> BusinessPartnerIdentityStatus.ACTIVE;
            case DEACTIVATED -> BusinessPartnerIdentityStatus.DEACTIVATED;
            case SUSPENDED -> BusinessPartnerIdentityStatus.SUSPENDED;
        };
    }
}
