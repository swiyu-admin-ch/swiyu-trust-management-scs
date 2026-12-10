package ch.admin.bj.swiyu.trust.management.modules.management.domain;

import ch.admin.bj.swiyu.trust.management.modules.common.exception.TrustStatementValidationFailedException;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.validation.SimpleErrors;

@Component
@RequiredArgsConstructor
public class TrustStatementPartnerLinkValidator {

    private final TrustStatementPartnerLinkRepository trustStatementPartnerLinkRepository;

    private static void validateTimeRangeIsInOrder(SimpleErrors issues, TrustStatementPartnerLink statement) {
        if (statement.getValidUntil().compareTo(statement.getValidFrom()) < 0) {
            issues.reject(
                "trust-statement.create.errors.timeframe-invalid",
                List.of(statement.getValidFrom(), statement.getValidUntil()).toArray(),
                "Field validUntil needs to be greater than validFrom."
            );
        }
    }

    /**
     * Validates the generic trust statement validations.
     * <p>
     * Validations performed:
     * - validUntil < validFrom
     * - That exactly one trust statement type can be valid for a given subject at a given time.
     */
    @SuppressWarnings("java:S1301") // Suppress warning about missing default in switch
    public void validateSubmission(TrustStatementPartnerLink partnerLink) {
        var issues = new SimpleErrors(partnerLink);
        validateTimeRangeIsInOrder(issues, partnerLink);
        if (partnerLink.getDetails() instanceof ProtectedVerificationAuthorizationV2Details) {
            validateNoOtherSubmissionWithSameSubjectIsActive(issues, partnerLink);
        }

        switch (partnerLink.getDetails()) {
            case IdentityV2Details details -> validateIdentityV2(issues, details);
            case
                NonComplianceV2Details _,
                ProtectedVerificationAuthorizationV2Details _,
                ProtectedIssuanceAuthorizationV2Details _,
                ProtectedIssuanceV2Details _,
                VerificationQueryV2Details _ -> {
                /* Nothing custom to validate */
            }
            default -> throw new IllegalArgumentException(
                // This should never happen due to sealed class
                "Unsupported trust statement details type: " + partnerLink.getDetails().getClass().getName()
            );
        }
        if (issues.hasErrors()) {
            throw new TrustStatementValidationFailedException(issues);
        }
    }

    private void validateIdentityV2(SimpleErrors issues, IdentityV2Details data) {
        if (!data.hasEntityNameInAnyLanguage()) {
            issues.reject("missing.entityName", "The field entityName must contain a value for at least one language.");
        }
    }

    private void validateNoOtherSubmissionWithSameSubjectIsActive(
        SimpleErrors issues,
        TrustStatementPartnerLink partnerLink
    ) {
        trustStatementPartnerLinkRepository
            .findAllBySubjectAndTypeAndStatusIsInAndValidFromBetweenAndValidUntilBetween(
                partnerLink.getSubject(),
                partnerLink.getType(),
                List.of(TrustStatementPartnerLinkStatus.ACTIVE),
                partnerLink.getValidFrom(),
                partnerLink.getValidUntil(),
                partnerLink.getValidFrom(),
                partnerLink.getValidUntil()
            )
            // do not include the entity itself
            .filter(concurringSubmission -> !concurringSubmission.getId().equals(partnerLink.getId()))
            .forEach(concurringSubmission ->
                issues.reject(
                    "trust-statement.create.errors.concurrent-trust-statement",
                    List.of(
                        concurringSubmission.getId(),
                        partnerLink.getValidFrom(),
                        partnerLink.getValidUntil()
                    ).toArray(),
                    "There is already a valid statement partnerLink (id:%s) between %s to %s.".formatted(
                        concurringSubmission.getId(),
                        partnerLink.getValidFrom(),
                        partnerLink.getValidUntil()
                    )
                )
            );
    }
}
