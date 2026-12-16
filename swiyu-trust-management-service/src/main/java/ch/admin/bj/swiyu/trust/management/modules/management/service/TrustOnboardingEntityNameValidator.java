package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static ch.admin.bj.swiyu.trust.management.modules.common.i18n.LocalizedMapConstants.DEFAULT_VALUE_KEY;
import static ch.admin.bj.swiyu.trust.management.modules.common.i18n.LocalizedMapConstants.DE_CH;
import static ch.admin.bj.swiyu.trust.management.modules.common.i18n.LocalizedMapConstants.EN_CH;
import static ch.admin.bj.swiyu.trust.management.modules.common.i18n.LocalizedMapConstants.FR_CH;
import static ch.admin.bj.swiyu.trust.management.modules.common.i18n.LocalizedMapConstants.IT_CH;
import static ch.admin.bj.swiyu.trust.management.modules.common.i18n.LocalizedMapConstants.RM_CH;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.experimental.UtilityClass;

/**
 * Allowlist for the language codes of an organisation name. Exact and case-sensitive, so keys the reviewer UI
 * does not render (e.g. {@code DE}, {@code Fr-ch}) can never be approved.
 */
@UtilityClass
public class TrustOnboardingEntityNameValidator {

    private static final List<String> ALLOWED_LANGUAGES = List.of(DE_CH, FR_CH, IT_CH, EN_CH, RM_CH);

    private static final Set<String> ALLOWED_KEYS = Stream.concat(
        Stream.of(DEFAULT_VALUE_KEY),
        ALLOWED_LANGUAGES.stream()
    ).collect(Collectors.toUnmodifiableSet());

    /**
     * Partner-facing reject reason.
     */
    public static final String UNSUPPORTED_LANGUAGE_MESSAGE =
        "Organisation name can only be provided in the languages " + String.join(", ", ALLOWED_LANGUAGES);

    /**
     * @param entityName the localized organisation name of a trust onboarding submission, may be {@code null}
     * @return whether every key of the map is {@code default} or one of the allowed Swiss language codes
     */
    public static boolean isValidEntityName(Map<String, String> entityName) {
        return entityName == null || ALLOWED_KEYS.containsAll(entityName.keySet());
    }

    /**
     * @throws IllegalArgumentException if the map contains a language code outside the allowlist
     */
    public static void validateEntityName(Map<String, String> entityName) {
        if (!isValidEntityName(entityName)) {
            throw new IllegalArgumentException(UNSUPPORTED_LANGUAGE_MESSAGE);
        }
    }
}
