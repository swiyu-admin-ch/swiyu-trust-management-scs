package ch.admin.bj.swiyu.trust.management.modules.management.api.task;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "TrustOnboardingTaskContactType", enumAsRef = true)
public enum TrustOnboardingTaskContactTypeDto {
    AUTHORISED_SIGNATORY,
    CONTACT_PERSON,
}
