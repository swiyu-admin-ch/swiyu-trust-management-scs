package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static ch.admin.bj.swiyu.trust.management.modules.management.service.TrustOnboardingEntityNameValidator.UNSUPPORTED_LANGUAGE_MESSAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TrustOnboardingEntityNameValidatorTest {

    @Test
    void isAllowed_whenOnlyDefault_thenTrue() {
        assertThat(
            TrustOnboardingEntityNameValidator.isValidEntityName(Map.of("default", "Example Organisation"))
        ).isTrue();
    }

    @Test
    void isAllowed_whenAllAllowedLanguageCodes_thenTrue() {
        var entityName = Map.of(
            "default",
            "Example Organisation",
            "de-CH",
            "Example Organisation DE",
            "fr-CH",
            "Example Organisation FR",
            "it-CH",
            "Example Organisation IT",
            "en-CH",
            "Example Organisation EN",
            "rm-CH",
            "Example Organisation RM"
        );

        assertThat(TrustOnboardingEntityNameValidator.isValidEntityName(entityName)).isTrue();
        assertThatNoException().isThrownBy(() -> TrustOnboardingEntityNameValidator.validateEntityName(entityName));
    }

    /**
     * Every variant outside the exact, case-sensitive allowlist is refused.
     */
    @ParameterizedTest
    @ValueSource(strings = { "DE", "de", "Fr-ch", "fr-ch", "zh-Hans", "xx-XX", "en", "de-CH-extra" })
    void isAllowed_whenLanguageCodeIsNotInAllowlist_thenFalse(String languageCode) {
        var entityName = Map.of(
            "default",
            "Example Organisation",
            languageCode,
            "Example Organisation in another language"
        );

        assertThat(TrustOnboardingEntityNameValidator.isValidEntityName(entityName)).isFalse();
    }

    @Test
    void validateAllowed_whenLanguageCodeIsNotInAllowlist_thenThrowsWithPartnerFacingMessage() {
        var entityName = Map.of("default", "Example Organisation", "DE", "Example Organisation DE");

        assertThatThrownBy(() -> TrustOnboardingEntityNameValidator.validateEntityName(entityName))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage(UNSUPPORTED_LANGUAGE_MESSAGE);
    }

    @Test
    void unsupportedLanguageMessage_listsTheAllowedLanguageCodes() {
        assertThat(UNSUPPORTED_LANGUAGE_MESSAGE).isEqualTo(
            "Organisation name can only be provided in the languages de-CH, fr-CH, it-CH, en-CH, rm-CH"
        );
    }
}
