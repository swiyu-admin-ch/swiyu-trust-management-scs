package ch.admin.bj.swiyu.trust.management.modules.management.domain;

import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditMetadata;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Table(name = "trust_statement")
@NoArgsConstructor
@Inheritance(strategy = InheritanceType.JOINED)
public class TrustStatementPartnerLink {

    @Embedded
    private final AuditMetadata audit = new AuditMetadata();

    @Id
    private UUID id;

    /**
     * The id of the business partner. Currently nullable only because of migration in EID-6609
     * Once this limitation is removed we can make it NOT NULL.
     */
    private UUID partnerId;

    @Enumerated(EnumType.STRING)
    private TrustStatementPartnerLinkType type;

    private String subject;
    private Instant validFrom;
    private Instant validUntil;

    @Enumerated(EnumType.STRING)
    private TrustStatementPartnerLinkStatus status;

    @Column(columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private TrustStatementDetails details;

    @Column(name = "status_list_metadata_id")
    private UUID statusListMetadataId;

    @Column(name = "status_list_index")
    private Integer statusListIndex;

    @Column(name = "protected_issuance_authorization_id")
    private UUID protectedIssuanceAuthorizationId;

    /**
     *
     * @param partnerId       BusinessPartnerId to whom the statement belongs to
     * @param type            Type of the TrustStatementPartnerLink
     * @param subject         Subject of the statement
     * @param validFrom       Not-valid-before time frame of statement
     * @param validUntil      Expiry time frame of statement
     * @param details         Statement details, based on the type
     * @param statusListEntry Statements statuslist position
     */
    protected TrustStatementPartnerLink(
        @NotNull UUID partnerId,
        TrustStatementPartnerLinkType type,
        String subject,
        Instant validFrom,
        Instant validUntil,
        TrustStatementDetails details,
        StatusListEntry statusListEntry
    ) {
        this.id = UUID.randomUUID();
        this.status = TrustStatementPartnerLinkStatus.CONFIRMED;
        this.partnerId = partnerId;
        this.type = type;
        this.subject = subject;
        this.validUntil = validUntil;
        this.validFrom = validFrom;
        this.details = details;
        this.statusListIndex = null;
        this.statusListMetadataId = null;
        if (statusListEntry != null) {
            this.statusListIndex = statusListEntry.allocatedIndex();
            this.statusListMetadataId = statusListEntry.statusListMetadataId();
        }
    }

    public static TrustStatementPartnerLink createIdentityV2(
        UUID partnerId,
        String subject,
        Instant validFrom,
        Instant validUntil,
        Map<String, String> entityName,
        List<IdentityV2Details.RegistryId> registryIds,
        Boolean isStateActor,
        StatusListEntry newStatusListEntry
    ) {
        var type = TrustStatementPartnerLinkType.TRUST_STATEMENT_IDENTITY_V2;
        return new TrustStatementPartnerLink(
            partnerId,
            type,
            subject,
            validFrom,
            validUntil,
            new IdentityV2Details(entityName, isStateActor, registryIds),
            newStatusListEntry
        );
    }

    public static TrustStatementPartnerLink createVerificationQueryV2(
        UUID partnerId,
        String subject,
        Instant validFrom,
        Instant validUntil,
        Map<String, String> purposeName,
        Map<String, String> purposeDescription,
        VerificationQueryV2Details.VerificationRequestObject request
    ) {
        var type = TrustStatementPartnerLinkType.PUBLIC_STATEMENT_VERIFICATION_QUERY_V2;
        return new TrustStatementPartnerLink(
            partnerId,
            type,
            subject,
            validFrom,
            validUntil,
            new VerificationQueryV2Details(purposeName, purposeDescription, request),
            null
        );
    }

    public static TrustStatementPartnerLink createNonComplianceV2(
        UUID partnerId,
        Instant validFrom,
        Instant validUntil,
        List<NonCompliantActorPublicationEntry> nonCompliantActors,
        StatusListEntry newStatusListEntry
    ) {
        var type = TrustStatementPartnerLinkType.TRUST_LIST_STATEMENT_NON_COMPLIANCE_V2;
        return new TrustStatementPartnerLink(
            partnerId,
            type,
            null,
            validFrom,
            validUntil,
            new NonComplianceV2Details(NonCompliantActorMapper.toNonComplianceV2Details(nonCompliantActors)),
            newStatusListEntry
        );
    }

    public static TrustStatementPartnerLink createProtectedVerificationAuthorizationV2(
        UUID partnerId,
        String subject,
        Instant validFrom,
        Instant validUntil,
        List<ProtectedVerificationAuthorizationV2Details.AuthorizableField> authorizedFields,
        StatusListEntry newStatusListEntry
    ) {
        var type = TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2;
        return new TrustStatementPartnerLink(
            partnerId,
            type,
            subject,
            validFrom,
            validUntil,
            new ProtectedVerificationAuthorizationV2Details(authorizedFields),
            newStatusListEntry
        );
    }

    public static TrustStatementPartnerLink createProtectedIssuanceAuthorizationV2(
        UUID partnerId,
        String subject,
        Instant validFrom,
        Instant validUntil,
        ProtectedIssuanceAuthorizationV2Details.ProtectedIssuanceAuthorization canIssue,
        StatusListEntry newStatusListEntry,
        UUID protectedIssuanceAuthorizationId
    ) {
        var type = TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2;
        var link = new TrustStatementPartnerLink(
            partnerId,
            type,
            subject,
            validFrom,
            validUntil,
            new ProtectedIssuanceAuthorizationV2Details(canIssue),
            newStatusListEntry
        );
        link.protectedIssuanceAuthorizationId = protectedIssuanceAuthorizationId;
        return link;
    }

    public static TrustStatementPartnerLink createProtectedIssuanceV2(
        UUID partnerId,
        Instant validFrom,
        Instant validUntil,
        List<String> protectedElements,
        StatusListEntry newStatusListEntry
    ) {
        var type = TrustStatementPartnerLinkType.TRUST_LIST_STATEMENT_PROTECTED_ISSUANCE_V2;
        return new TrustStatementPartnerLink(
            partnerId,
            type,
            null,
            validFrom,
            validUntil,
            new ProtectedIssuanceV2Details(protectedElements),
            newStatusListEntry
        );
    }

    public void persistReferencesAfterPublicationSucceeded(TrustStatementPartnerLinkStatus newStatus) {
        this.status = newStatus;
    }

    public void markAsInactive() {
        if (this.status != TrustStatementPartnerLinkStatus.ACTIVE) {
            throw new IllegalStateException("A trust statement can only move to inactive from an active state.");
        }
        this.status = TrustStatementPartnerLinkStatus.INACTIVE;
    }

    /**
     * Strips everything that belongs to the hard-deleted business partner from this statement. The row survives as a
     * {@link TrustStatementPartnerLinkType#STATEMENT_TOMBSTONE} because the status list is generated from the
     * {@code INACTIVE} rows of a status list - deleting the row would drop its revoke bit on the next publication.
     * The partner id stays so a retried deletion still finds the row; the status list reference stays so the
     * revocation keeps working.
     */
    public void convertToTombstone() {
        if (this.type == TrustStatementPartnerLinkType.STATEMENT_TOMBSTONE) {
            return;
        }
        this.type = TrustStatementPartnerLinkType.STATEMENT_TOMBSTONE;
        this.status = TrustStatementPartnerLinkStatus.INACTIVE;
        this.subject = null;
        this.details = null;
        this.protectedIssuanceAuthorizationId = null;
    }

    public boolean isNew() {
        return id == null;
    }
}
