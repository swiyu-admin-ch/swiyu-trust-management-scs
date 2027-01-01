package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static ch.admin.bj.swiyu.trust.management.modules.management.service.BusinessPartnerIdentityMapper.toBusinessPartnerIdentityStatus;
import static ch.admin.bj.swiyu.trust.management.modules.management.service.BusinessPartnerIdentityMapper.toBusinessPartnerIdentityStatusDto;
import static ch.admin.bj.swiyu.trust.management.modules.management.service.BusinessPartnerIdentityMapper.toRelevantInformationUpdate;
import static ch.admin.bj.swiyu.trust.management.test.BusinessPartnerIdentityTestData.businessPartnerIdentityExpiringIn30Days;
import static ch.admin.bj.swiyu.trust.management.test.TrustOnboardingSubmissionTestData.trustOnboardingSubmission;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ch.admin.bj.swiyu.trust.client.core.business.internal.model.TrustOnboardingSubmissionDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.BusinessPartnerIdentityStatusDto;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class BusinessPartnerIdentityMapperTest {

    @ParameterizedTest
    @EnumSource(BusinessPartnerIdentityStatus.class)
    void toBusinessPartnerIdentityStatusDto_mapsEveryStatus(BusinessPartnerIdentityStatus status) {
        assertThat(toBusinessPartnerIdentityStatusDto(status).name()).isEqualTo(status.name());
    }

    @ParameterizedTest
    @EnumSource(BusinessPartnerIdentityStatusDto.class)
    void toBusinessPartnerIdentityStatus_mapsEveryStatus(BusinessPartnerIdentityStatusDto status) {
        assertThat(toBusinessPartnerIdentityStatus(status).name()).isEqualTo(status.name());
    }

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
