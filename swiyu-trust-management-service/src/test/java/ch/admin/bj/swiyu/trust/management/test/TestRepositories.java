package ch.admin.bj.swiyu.trust.management.test;

import ch.admin.bj.swiyu.trust.management.modules.management.domain.*;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent.DomainEventLogRepository;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.task.*;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementRepository;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.VcSchemaRepository;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.test.context.transaction.TestTransaction;

/**
 * Convenience class for Integration Tests for the following reasons:
 *
 * <ul>
 *     <li>Simple access for cleaning data in between tests and commiting transactions</li>
 *     <li>Simple access to a repo (inject only this one)</li>
 * </ul>
 */
@Component
@AllArgsConstructor
public class TestRepositories {

    public final NonCompliantActorRepository nonCompliantActor;
    public final DomainEventLogRepository domainEventLog;
    public final TrustStatementPartnerLinkRepository trustStatementPartnerLink;
    public final BusinessPartnerIdentityRepository businessPartnerIdentity;
    public final BusinessPartnerRepository businessPartner;
    public final BusinessPartnerViewRepository businessPartnerView;
    public final ProtectedVerificationAuthorizationRepository protectedVerification;
    public final StatementRepository statement;
    public final TaskRepository task;
    public final ProtectedVerificationRequestTaskRepository protectedVerificationRequestTask;
    public final ProtectedVerificationAuthorizationRepository protectedVerificationAuthorization;
    public final TrustOnboardingTaskRepository trustOnboardingTask;
    public final StatusListMetadataRepository statusListMetadata;
    public final TrustAddDidTaskRepository trustAddDidTask;
    public final DeleteBusinessPartnerTaskRepository deleteBusinessPartnerTask;
    public final VcSchemaPartnerLinkRepository vcSchemaPartnerLink;
    public final ProtectedIssuanceAuthorizationRepository protectedIssuanceAuthorization;
    public final ProtectedIssuanceEntryRepository protectedIssuanceEntry;
    public final VcSchemaRepository vcSchema;

    /**
     * Opens a new Transaction. Might be useful if there are multiple transactions are needed within a test.
     */
    public void startNewTransaction() {
        TestTransaction.start();
    }

    public void commit() {
        TestTransaction.flagForCommit();
        TestTransaction.end();
    }

    public StatusListEntry generateStatusListEntry() {
        var statusListId = UUID.randomUUID();
        this.statusListMetadata.save(new StatusListMetadata(statusListId, "http://test.status.registry.local", 1));
        return new StatusListEntry(statusListId, 0);
    }
}
