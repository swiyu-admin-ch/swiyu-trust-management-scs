package ch.admin.bj.swiyu.trust.management.modules.management.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.Set;

/**
 * The part of a trust onboarding submission that shapes the business partner identity. A null field means "not
 * carried by this submission type" and keeps the stored value.
 */
public record BusinessPartnerIdentityRelevantInformationUpdate(
    Map<String, String> entityName,
    String uid,
    Boolean isRegisteredInCommercialRegister,
    String correspondingLanguage,
    Boolean isStateActor,
    @NotNull Set<@NotBlank String> trustedIdentifier
) {}
