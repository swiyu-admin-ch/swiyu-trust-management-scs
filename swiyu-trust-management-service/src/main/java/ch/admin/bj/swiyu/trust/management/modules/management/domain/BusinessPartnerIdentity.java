package ch.admin.bj.swiyu.trust.management.modules.management.domain;

import static ch.admin.bj.swiyu.trust.management.modules.common.date.DateTimeHelper.today;

import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditMetadata;
import ch.admin.bj.swiyu.trust.management.modules.common.i18n.ValidLocalizedMap;
import com.google.common.annotations.VisibleForTesting;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.Period;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * Serves as an abstraction layer between the different input channels (TrustOnboardingSubmission, AddDidSubmission)
 * and the statements which express the current identity (IdentityTrustStatementV1,IdentityTrustStatementV2)
 */
@Entity
@EntityListeners(AuditingEntityListener.class)
@Valid
@NoArgsConstructor
@Getter
@ToString
public class BusinessPartnerIdentity {

    @NotNull
    @Column(name = "trusted_identifier", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private final Set<@NotBlank String> trustedIdentifier = new HashSet<>(); // DIDs to represent the BPI

    @Embedded
    private final AuditMetadata audit = new AuditMetadata();

    @Id
    private UUID id;

    @NotNull
    @ValidLocalizedMap
    @Column(name = "partner_name", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<@NotBlank String, @NotBlank String> entityName;

    private Instant lastActivated;
    private String uid;

    @NotNull
    private Boolean isRegisteredInCommercialRegister;

    private String correspondingLanguage;

    @Enumerated(EnumType.STRING)
    private BusinessPartnerIdentityStatus status;

    @NotNull
    private Boolean isStateActor;

    private Instant validUntil;
    private Instant lastIssuanceAt;

    @NotNull
    @Version
    private Long version;

    @SuppressWarnings({ "java:S107" })
    public BusinessPartnerIdentity(
        @NotNull UUID partnerId,
        Map<String, String> entityName,
        Instant lastActivated,
        String uid,
        boolean isRegisteredInCommercialRegister,
        String correspondingLanguage,
        BusinessPartnerIdentityStatus status,
        Boolean isStateActor,
        Instant validUntil,
        Instant lastIssuanceAt,
        @NotNull Set<@NotBlank String> trustedIdentifier
    ) {
        this.id = partnerId;
        this.entityName = entityName;
        this.lastActivated = lastActivated;
        this.uid = uid;
        this.isRegisteredInCommercialRegister = isRegisteredInCommercialRegister;
        this.correspondingLanguage = correspondingLanguage;
        this.status = status;
        this.isStateActor = isStateActor;
        this.validUntil = validUntil;
        this.lastIssuanceAt = lastIssuanceAt;
        this.trustedIdentifier.addAll(trustedIdentifier);
    }

    public void activate(Period businessPartnerIdentityValidity) {
        status = BusinessPartnerIdentityStatus.ACTIVE;
        validUntil = today().plus(businessPartnerIdentityValidity).toInstant();
        lastActivated = Instant.now();
    }

    public void deactivate() {
        status = BusinessPartnerIdentityStatus.DEACTIVATED;
    }

    /**
     * Removes one DID from the trusted identifiers, so that no trust statement is issued for it any more. The identity
     * loses its trust status ({@link BusinessPartnerIdentityStatus#DEACTIVATED}) with its last trusted DID; its
     * validity is kept.
     *
     * @return {@code true} if this call deactivated the identity, i.e. it was active and the DID was its last trusted
     *     one; {@code false} if trusted DIDs are left or the identity was not active before
     * @throws IllegalArgumentException if the DID is not a trusted identifier of this identity
     */
    public boolean untrustIdentifier(String identifier) {
        var wasActive = isActive();
        if (!trustedIdentifier.remove(identifier)) {
            throw new IllegalArgumentException(
                "Validation failed: '%s' is not a trusted identifier of business partner identity '%s'.".formatted(
                    identifier,
                    id
                )
            );
        }
        if (trustedIdentifier.isEmpty()) {
            deactivate();
        }
        return wasActive && !isActive();
    }

    /**
     * Removes all trusted identifiers, see {@link #untrustIdentifier}; the identity is deactivated.
     *
     * @return the DIDs that were trusted before
     * @throws IllegalArgumentException if the identity has no trusted identifier
     */
    public Set<String> untrustAllIdentifiers() {
        if (trustedIdentifier.isEmpty()) {
            throw new IllegalArgumentException(
                "Validation failed: business partner identity '%s' has no trusted identifier.".formatted(id)
            );
        }
        var untrusted = Set.copyOf(trustedIdentifier);
        trustedIdentifier.clear();
        deactivate();
        return untrusted;
    }

    public void updateLastIssuance() {
        lastIssuanceAt = Instant.now();
    }

    @VisibleForTesting // only used for unit test
    public void setVersion(long version) {
        this.version = version;
    }

    @VisibleForTesting
    public void overrideFrom(BusinessPartnerIdentity source) {
        this.id = source.id;
        this.entityName = source.entityName;
        this.lastActivated = source.lastActivated;
        this.uid = source.uid;
        this.isRegisteredInCommercialRegister = source.isRegisteredInCommercialRegister;
        this.correspondingLanguage = source.correspondingLanguage;
        this.status = source.status;
        this.isStateActor = source.isStateActor;
        this.validUntil = source.validUntil;
        this.lastIssuanceAt = source.lastIssuanceAt;
    }

    public boolean isActive() {
        return status == BusinessPartnerIdentityStatus.ACTIVE;
    }

    public void applyRelevantInformationUpdate(BusinessPartnerIdentityRelevantInformationUpdate source) {
        this.entityName = source.entityName();
        this.uid = source.uid();
        this.isRegisteredInCommercialRegister = source.isRegisteredInCommercialRegisterOr(
            this.isRegisteredInCommercialRegister
        );
        this.correspondingLanguage = source.correspondingLanguage();
        this.isStateActor = source.isStateActor();
        this.trustedIdentifier.clear();
        this.trustedIdentifier.addAll(source.trustedIdentifier());
    }
}
