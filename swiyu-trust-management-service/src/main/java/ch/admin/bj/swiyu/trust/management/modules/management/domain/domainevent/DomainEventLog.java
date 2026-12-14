package ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent;

import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditMetadata;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Table(name = "domain_event_log")
@NoArgsConstructor
public class DomainEventLog {

    @Embedded
    @NotNull
    private final AuditMetadata auditMetadata = new AuditMetadata();

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @NotNull
    private DomainEventType eventType;

    @NotNull
    private Instant triggeredAt;

    /**
     * The full name of the user who triggered the event, e.g. "John Doe".
     */
    @NotNull
    private String triggeredBy;

    private UUID taskId;

    private UUID nonCompliantActorId;
    private UUID protectedIssuanceEntryId;
    private UUID businessPartnerId;
    private UUID protectedIssuanceAuthorizationId;
    private String partnerNote;
    private String internalNote;
    private UUID protectedVerificationAuthorizationId;
    private String trustedIdentifier;

    public static DomainEventLog createTaskDomainEventLog(DomainEventType eventType, String triggeredBy, UUID taskId) {
        var domainEventLog = new DomainEventLog();
        domainEventLog.eventType = eventType;
        domainEventLog.triggeredAt = Instant.now();
        domainEventLog.triggeredBy = triggeredBy;
        domainEventLog.taskId = taskId;
        return domainEventLog;
    }

    public static DomainEventLog createTaskDomainEventLog(
        DomainEventType eventType,
        String triggeredBy,
        UUID taskId,
        String partnerNote,
        String internalNote
    ) {
        var domainEventLog = new DomainEventLog();
        domainEventLog.eventType = eventType;
        domainEventLog.triggeredAt = Instant.now();
        domainEventLog.triggeredBy = triggeredBy;
        domainEventLog.taskId = taskId;
        domainEventLog.partnerNote = partnerNote;
        domainEventLog.internalNote = internalNote;
        return domainEventLog;
    }

    public static DomainEventLog createNonCompliantActorDomainEventLog(
        DomainEventType eventType,
        String triggeredBy,
        UUID nonCompliantActorId
    ) {
        var domainEventLog = new DomainEventLog();
        domainEventLog.eventType = eventType;
        domainEventLog.triggeredAt = Instant.now();
        domainEventLog.triggeredBy = triggeredBy;
        domainEventLog.nonCompliantActorId = nonCompliantActorId;
        return domainEventLog;
    }

    public static DomainEventLog createProtectedIssuanceEntryDomainEventLog(
        DomainEventType eventType,
        String triggeredBy,
        UUID protectedIssuanceEntryId
    ) {
        var domainEventLog = new DomainEventLog();
        domainEventLog.eventType = eventType;
        domainEventLog.triggeredAt = Instant.now();
        domainEventLog.triggeredBy = triggeredBy;
        domainEventLog.protectedIssuanceEntryId = protectedIssuanceEntryId;
        return domainEventLog;
    }

    public static DomainEventLog createProtectedVerificationAuthorizationDomainEventLog(
        DomainEventType eventType,
        String triggeredBy,
        UUID protectedVerificationAuthorizationId,
        UUID businessPartnerId
    ) {
        var domainEventLog = new DomainEventLog();
        domainEventLog.eventType = eventType;
        domainEventLog.triggeredAt = Instant.now();
        domainEventLog.triggeredBy = triggeredBy;
        domainEventLog.protectedVerificationAuthorizationId = protectedVerificationAuthorizationId;
        domainEventLog.businessPartnerId = businessPartnerId;
        return domainEventLog;
    }

    public static DomainEventLog createProtectedIssuanceAuthorizationDomainEventLog(
        DomainEventType eventType,
        String triggeredBy,
        UUID protectedIssuanceAuthorizationId,
        UUID businessPartnerId
    ) {
        var domainEventLog = new DomainEventLog();
        domainEventLog.eventType = eventType;
        domainEventLog.triggeredAt = Instant.now();
        domainEventLog.triggeredBy = triggeredBy;
        domainEventLog.protectedIssuanceAuthorizationId = protectedIssuanceAuthorizationId;
        domainEventLog.businessPartnerId = businessPartnerId;
        return domainEventLog;
    }

    public static DomainEventLog createTrustedIdentifierDomainEventLog(
        DomainEventType eventType,
        String triggeredBy,
        UUID businessPartnerId,
        String trustedIdentifier
    ) {
        var domainEventLog = new DomainEventLog();
        domainEventLog.eventType = eventType;
        domainEventLog.triggeredAt = Instant.now();
        domainEventLog.triggeredBy = triggeredBy;
        domainEventLog.businessPartnerId = businessPartnerId;
        domainEventLog.trustedIdentifier = trustedIdentifier;
        return domainEventLog;
    }
}
