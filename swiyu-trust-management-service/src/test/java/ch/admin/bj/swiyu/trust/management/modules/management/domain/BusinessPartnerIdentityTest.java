package ch.admin.bj.swiyu.trust.management.modules.management.domain;

import static ch.admin.bj.swiyu.trust.management.test.BusinessPartnerIdentityTestData.businessPartnerIdentityExpiringIn30Days;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BusinessPartnerIdentityTest {

    private static BusinessPartnerIdentityRelevantInformationUpdate update(Boolean isRegisteredInCommercialRegister) {
        return new BusinessPartnerIdentityRelevantInformationUpdate(
            Map.of("default", "Test Partner"),
            "CHE-123-456-789",
            isRegisteredInCommercialRegister,
            "de-CH",
            false,
            Set.of("did:proven")
        );
    }

    @Test
    void applyRelevantInformationUpdate_isRegisteredInCommercialRegisterNull_keepsCurrentValue() {
        // Given - an identity of a partner that is registered in the commercial register
        var bpi = businessPartnerIdentityExpiringIn30Days();
        assertThat(bpi.getIsRegisteredInCommercialRegister()).isTrue();

        // When - a re-verification arrives, which does not carry the flag
        bpi.applyRelevantInformationUpdate(update(null));

        // Then
        assertThat(bpi.getIsRegisteredInCommercialRegister()).isTrue();
    }

    @Test
    void applyRelevantInformationUpdate_isRegisteredInCommercialRegisterSet_overwritesCurrentValue() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();

        // When - a registration carries the flag and is authoritative
        bpi.applyRelevantInformationUpdate(update(false));

        // Then
        assertThat(bpi.getIsRegisteredInCommercialRegister()).isFalse();
    }

    @Test
    void applyRelevantInformationUpdate_replacesTrustedIdentifiers() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();
        assertThat(bpi.getTrustedIdentifier()).containsExactlyInAnyOrder("did1", "did2");

        // When
        bpi.applyRelevantInformationUpdate(update(null));

        // Then
        assertThat(bpi.getTrustedIdentifier()).containsExactly("did:proven");
    }

    @Test
    void untrustIdentifier_otherDidLeft_removesTheDidAndStaysActive() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();
        var validUntil = bpi.getValidUntil();

        // When
        var deactivated = bpi.untrustIdentifier("did1");

        // Then
        assertThat(deactivated).isFalse();
        assertThat(bpi.getTrustedIdentifier()).containsExactly("did2");
        assertThat(bpi.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.ACTIVE);
        assertThat(bpi.getValidUntil()).isEqualTo(validUntil);
    }

    @Test
    void untrustIdentifier_lastDid_deactivatesAndKeepsTheValidity() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();
        var validUntil = bpi.getValidUntil();
        bpi.untrustIdentifier("did1");

        // When
        var deactivated = bpi.untrustIdentifier("did2");

        // Then
        assertThat(deactivated).isTrue();
        assertThat(bpi.getTrustedIdentifier()).isEmpty();
        assertThat(bpi.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        assertThat(bpi.getValidUntil()).isEqualTo(validUntil);
    }

    @Test
    void untrustIdentifier_lastDidOfDeactivatedIdentity_doesNotReportADeactivation() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();
        bpi.untrustIdentifier("did1");
        bpi.deactivate();

        // When
        var deactivated = bpi.untrustIdentifier("did2");

        // Then
        assertThat(deactivated).isFalse();
        assertThat(bpi.getTrustedIdentifier()).isEmpty();
        assertThat(bpi.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
    }

    @Test
    void untrustIdentifier_notTrusted_isRefusedAndChangesNothing() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();

        // When / Then
        assertThatThrownBy(() -> bpi.untrustIdentifier("did:unknown"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("did:unknown");
        assertThat(bpi.getTrustedIdentifier()).containsExactlyInAnyOrder("did1", "did2");
        assertThat(bpi.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.ACTIVE);
    }

    @Test
    void untrustAllIdentifiers_returnsTheDidsAndDeactivatesKeepingTheValidity() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();
        var validUntil = bpi.getValidUntil();

        // When
        var untrusted = bpi.untrustAllIdentifiers();

        // Then
        assertThat(untrusted).containsExactlyInAnyOrder("did1", "did2");
        assertThat(bpi.getTrustedIdentifier()).isEmpty();
        assertThat(bpi.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        assertThat(bpi.getValidUntil()).isEqualTo(validUntil);
    }

    @Test
    void untrustAllIdentifiers_noTrustedDid_isRefused() {
        // Given
        var bpi = businessPartnerIdentityExpiringIn30Days();
        bpi.untrustAllIdentifiers();

        // When / Then
        assertThatThrownBy(bpi::untrustAllIdentifiers).isInstanceOf(IllegalArgumentException.class);
    }
}
