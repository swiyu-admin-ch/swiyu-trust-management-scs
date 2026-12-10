package ch.admin.bj.swiyu.trust.management.modules.management.domain.details;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum TrustStatementPartnerLinkType {
    // Trust Protocol 2.0
    // Does not utilize the second parameter. Can be if we contract TP1.0 compatibility
    TRUST_STATEMENT_IDENTITY_V2("TrustStatementIdentityV2"),
    TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2("TrustStatementVerificationV2"),
    TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2("TrustStatementIssuanceV2"),
    TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2("TrustListStatementNonComplianceV2"),
    TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2("TrustListStatementProtectedIssuanceV2"),
    PUBLIC_STATEMENT_VERIFICATION_QUERY_V2("PublicStatementVerificationQueryV2"),

    /**
     * Technical row left behind when the owning business partner is hard deleted. It carries no partner data any more
     * (no subject, no details) and is only kept so that the status list keeps the revoke bit of its index. Never
     * issued, published or deactivated, and never shown in the API.
     */
    STATEMENT_TOMBSTONE(null);

    public final String id;
}
