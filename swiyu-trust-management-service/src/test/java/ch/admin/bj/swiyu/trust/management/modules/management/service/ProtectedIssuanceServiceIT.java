package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentity;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityRepository;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityStatus;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedIssuanceAuthorization;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedIssuanceAuthorizationRepository;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedIssuanceEntry;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.ProtectedIssuanceEntryRepository;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLink;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLinkRepository;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLinkStatus;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.ProtectedIssuanceAuthorizationV2Details;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.publisher.OutboxEventPublisher;
import ch.admin.bj.swiyu.trust.management.test.DataJpaTestConfiguration;
import ch.admin.bj.swiyu.trust.management.test.PostgreSQLContainerInitializer;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = PostgreSQLContainerInitializer.class)
@DataJpaTest
@Import({ ProtectedIssuanceService.class, DataJpaTestConfiguration.class })
@ActiveProfiles("test")
class ProtectedIssuanceServiceIT {

    @Autowired
    ProtectedIssuanceService protectedIssuanceService;

    @Autowired
    ProtectedIssuanceEntryRepository protectedIssuanceEntryRepository;

    @Autowired
    ProtectedIssuanceAuthorizationRepository protectedIssuanceAuthorizationRepository;

    @Autowired
    BusinessPartnerIdentityRepository businessPartnerIdentityRepository;

    @Autowired
    TrustStatementPartnerLinkRepository trustStatementPartnerLinkRepository;

    @MockitoBean
    TrustStatementService trustStatementService;

    @MockitoBean
    OutboxEventPublisher outboxEventPublisher;

    @MockitoBean
    DomainEventService domainEventService;

    private static BusinessPartnerIdentity businessPartnerIdentity(UUID partnerId) {
        return new BusinessPartnerIdentity(
            partnerId,
            Map.of("default", "Acme AG"),
            Instant.now(),
            "CHE-123.456.789",
            true,
            "de",
            BusinessPartnerIdentityStatus.ACTIVE,
            false,
            Instant.now().plusSeconds(3600),
            null,
            Set.of()
        );
    }

    @BeforeEach
    void setUp() {
        trustStatementPartnerLinkRepository.deleteAllInBatch();
        protectedIssuanceAuthorizationRepository.deleteAllInBatch();
        protectedIssuanceEntryRepository.deleteAllInBatch();
        businessPartnerIdentityRepository.deleteAllInBatch();
    }

    @Test
    void hardDeleteByPartnerId_deletesOnlyThatPartnersAuthorizationsAndKeepsTheEntries() {
        var entry = protectedIssuanceEntryRepository.saveAndFlush(
            new ProtectedIssuanceEntry(
                UUID.randomUUID(),
                "https://trust-reg.example.ch/api/v1/vc-schema/mySchema",
                Instant.now(),
                Map.of("default", "Example")
            )
        );
        var partnerId = UUID.randomUUID();
        var otherPartnerId = UUID.randomUUID();
        businessPartnerIdentityRepository.saveAndFlush(businessPartnerIdentity(partnerId));
        businessPartnerIdentityRepository.saveAndFlush(businessPartnerIdentity(otherPartnerId));
        protectedIssuanceAuthorizationRepository.saveAndFlush(
            new ProtectedIssuanceAuthorization(UUID.randomUUID(), partnerId, entry.getId(), Map.of("default", "Reason"))
        );
        var otherPartnerAuthorization = protectedIssuanceAuthorizationRepository.saveAndFlush(
            new ProtectedIssuanceAuthorization(
                UUID.randomUUID(),
                otherPartnerId,
                entry.getId(),
                Map.of("default", "Reason")
            )
        );

        protectedIssuanceService.hardDeleteByPartnerId(partnerId);

        assertThat(protectedIssuanceAuthorizationRepository.findAll()).containsExactly(otherPartnerAuthorization);
        assertThat(protectedIssuanceEntryRepository.findById(entry.getId())).isPresent();

        protectedIssuanceService.hardDeleteByPartnerId(partnerId);

        assertThat(protectedIssuanceAuthorizationRepository.findAll()).containsExactly(otherPartnerAuthorization);
    }

    @Test
    void removeAuthorization_revokesTheActivePiaStatementsOfThatAuthorizationOnly() {
        var entry = protectedIssuanceEntryRepository.saveAndFlush(entry("urn:vct:removed"));
        var partnerId = UUID.randomUUID();
        businessPartnerIdentityRepository.saveAndFlush(businessPartnerIdentity(partnerId));
        var authorization = protectedIssuanceAuthorizationRepository.saveAndFlush(authorization(partnerId, entry));
        var otherAuthorization = protectedIssuanceAuthorizationRepository.saveAndFlush(
            authorization(partnerId, protectedIssuanceEntryRepository.saveAndFlush(entry("urn:vct:kept")))
        );
        var revoked1 = activePiaStatement(partnerId, "did:a", authorization);
        var revoked2 = activePiaStatement(partnerId, "did:b", authorization);
        var kept = activePiaStatement(partnerId, "did:a", otherAuthorization);

        protectedIssuanceService.removeAuthorization(authorization.getId(), "Tergum Ops");

        verify(trustStatementService).deactivateTrustStatement(eq(revoked1.getId()), any());
        verify(trustStatementService).deactivateTrustStatement(eq(revoked2.getId()), any());
        verify(trustStatementService, never()).deactivateTrustStatement(eq(kept.getId()), any());
        assertThat(protectedIssuanceAuthorizationRepository.findAll()).containsExactly(otherAuthorization);
    }

    @Test
    void deleteProtectedIssuanceEntry_revokesThePiaStatementsOfAllAuthorizedPartners() {
        var entry = protectedIssuanceEntryRepository.saveAndFlush(entry("urn:vct:removed"));
        var partnerId = UUID.randomUUID();
        var otherPartnerId = UUID.randomUUID();
        businessPartnerIdentityRepository.saveAndFlush(businessPartnerIdentity(partnerId));
        businessPartnerIdentityRepository.saveAndFlush(businessPartnerIdentity(otherPartnerId));
        var statement = activePiaStatement(
            partnerId,
            "did:a",
            protectedIssuanceAuthorizationRepository.saveAndFlush(authorization(partnerId, entry))
        );
        var otherPartnerStatement = activePiaStatement(
            otherPartnerId,
            "did:b",
            protectedIssuanceAuthorizationRepository.saveAndFlush(authorization(otherPartnerId, entry))
        );

        protectedIssuanceService.deleteProtectedIssuanceEntry(entry.getId(), "Tergum Ops");

        verify(trustStatementService).deactivateTrustStatement(eq(statement.getId()), any());
        verify(trustStatementService).deactivateTrustStatement(eq(otherPartnerStatement.getId()), any());
        assertThat(protectedIssuanceAuthorizationRepository.findAll()).isEmpty();
        assertThat(protectedIssuanceEntryRepository.findById(entry.getId())).isEmpty();
    }

    private TrustStatementPartnerLink activePiaStatement(
        UUID partnerId,
        String subject,
        ProtectedIssuanceAuthorization authorization
    ) {
        var link = TrustStatementPartnerLink.createProtectedIssuanceAuthorizationV2(
            partnerId,
            subject,
            Instant.now(),
            Instant.now().plusSeconds(3600),
            new ProtectedIssuanceAuthorizationV2Details.ProtectedIssuanceAuthorization(
                "urn:vct",
                Map.of("default", "Example"),
                null
            ),
            null,
            authorization.getId()
        );
        link.persistReferencesAfterPublicationSucceeded(TrustStatementPartnerLinkStatus.ACTIVE);
        return trustStatementPartnerLinkRepository.saveAndFlush(link);
    }

    private static ProtectedIssuanceEntry entry(String vct) {
        return new ProtectedIssuanceEntry(UUID.randomUUID(), vct, Instant.now(), Map.of("default", "Example"));
    }

    private static ProtectedIssuanceAuthorization authorization(UUID partnerId, ProtectedIssuanceEntry entry) {
        return new ProtectedIssuanceAuthorization(UUID.randomUUID(), partnerId, entry.getId(), null);
    }
}
