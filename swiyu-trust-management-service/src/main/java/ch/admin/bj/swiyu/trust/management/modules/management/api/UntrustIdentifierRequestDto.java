package ch.admin.bj.swiyu.trust.management.modules.management.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * The DID is passed in the body rather than in the path, since a DID contains characters such as {@code :} and
 * {@code %} that are awkward in a URL path.
 */
@Schema(name = "UntrustIdentifierRequest")
public record UntrustIdentifierRequestDto(
    @NotBlank
    @Schema(description = "The trusted DID of the business partner to remove the trust from")
    String identifier
) {}
