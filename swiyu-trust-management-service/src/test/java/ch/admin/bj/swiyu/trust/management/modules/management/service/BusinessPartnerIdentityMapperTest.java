package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static ch.admin.bj.swiyu.trust.management.modules.management.service.BusinessPartnerIdentityMapper.toRelevantInformationUpdate;
import static ch.admin.bj.swiyu.trust.management.test.BusinessPartnerIdentityTestData.businessPartnerIdentityExpiringIn30Days;
import static ch.admin.bj.swiyu.trust.management.test.TrustOnboardingSubmissionTestData.trustOnboardingSubmission;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ch.admin.bj.swiyu.trust.client.core.business.internal.model.TrustOnboardingSubmissionDto;
import org.junit.jupiter.api.Test;

class BusinessPartnerIdentityMapperTest {

    @Test
    void toRelevantInformationUpdate_renewalThrowsException() {
        // Given
        var submission = trustOnboardingSubmission();
        submission.setType(TrustOnboardingSubmissionDto.TypeEnum.RENEWAL);
        submission.setRegistryIds(null);
        submission.setIsRegisteredInCommercialRegister(false);

        // When
        assertThrows(IllegalArgumentException.class, () -> toRelevantInformationUpdate(submission));
    }

    @Test
    void toRelevantInformationUpdate_registrationUsesSubmittedValues() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();
        var submission = trustOnboardingSubmission();
        submission.setType(TrustOnboardingSubmissionDto.TypeEnum.REGISTRATION);
        submission.setRegistryIds(java.util.Map.of("uid", "NEW-UID"));
        submission.setIsRegisteredInCommercialRegister(false);

        // When
        var result = toRelevantInformationUpdate(submission);

        // Then
        assertThat(result.uid()).isEqualTo("NEW-UID");
        assertThat(result.isStateActor()).isTrue();
        assertThat(result.isRegisteredInCommercialRegister()).isFalse();
    }

    @Test
    void toRelevantInformationUpdate_profileChangeUsesSubmittedValues() {
        // Given
        var submission = trustOnboardingSubmission();
        submission.setType(TrustOnboardingSubmissionDto.TypeEnum.PROFILE_CHANGE_MANDATORY);
        submission.setIsRegisteredInCommercialRegister(false);

        // When
        var result = toRelevantInformationUpdate(submission);

        // Then
        assertThat(result.uid()).isEqualTo("123456");
        assertThat(result.isStateActor()).isTrue();
        assertThat(result.isRegisteredInCommercialRegister()).isFalse();
    }
}
