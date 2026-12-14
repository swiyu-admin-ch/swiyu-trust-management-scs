package ch.admin.bj.swiyu.trust.management.modules.management.service;

import static ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent.DomainEventType.PROTECTED_VERIFICATION_AUTHORIZATION_ADDED;
import static ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent.DomainEventType.PROTECTED_VERIFICATION_AUTHORIZATION_REMOVED;
import static ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent.DomainEventType.TRUSTED_IDENTIFIER_REMOVED;
import static java.time.Duration.ofSeconds;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.*;

import ch.admin.bj.swiyu.messagetype.ti.TiBusinessPartnerIdentityActivatedEvent;
import ch.admin.bj.swiyu.messagetype.ti.TiBusinessPartnerIdentityDeactivatedEvent;
import ch.admin.bj.swiyu.messagetype.ti.TiBusinessPartnerIdentityUpdatedEvent;
import ch.admin.bj.swiyu.trust.client.core.business.internal.api.IdentifierApi;
import ch.admin.bj.swiyu.trust.client.core.business.internal.api.TrustOnboardingSubmissionApi;
import ch.admin.bj.swiyu.trust.management.modules.common.audit.AuditPublisher;
import ch.admin.bj.swiyu.trust.management.modules.common.exception.ResourceNotFoundException;
import ch.admin.bj.swiyu.trust.management.modules.management.api.AuthorizableFieldDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.BusinessPartnerIdentityFilterDto;
import ch.admin.bj.swiyu.trust.management.modules.management.api.ProtectedVerificationAuthorizationRequestDto;
import ch.admin.bj.swiyu.trust.management.modules.management.config.DefaultIdentityProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.config.TrustOnboardingTaskProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.config.issuer.IssuerJwtProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.*;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.corebusiness.IssuerTrustRootProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.details.TrustStatementPartnerLinkType;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.domainevent.DomainEventLog;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.publisher.OutboxEventPublisher;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.Statement;
import ch.admin.bj.swiyu.trust.management.modules.registry.service.JsonJwtDeserializer;
import ch.admin.bj.swiyu.trust.management.modules.registry.service.TrustRegistryService;
import ch.admin.bj.swiyu.trust.management.test.*;
import java.time.Instant;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.junit.jupiter.Testcontainers;

@ActiveProfiles("test")
@DataJpaTest
@Testcontainers
@ContextConfiguration(initializers = PostgreSQLContainerInitializer.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(
    {
        BusinessPartnerIdentityDomainService.class,
        NonCompliantActorDidsResolver.class,
        TrustStatementService.class,
        TrustStatementPartnerLinkValidator.class,
        TrustRegistryService.class,
        TrustOnboardingTaskService.class,
        StatusListServiceTestConfiguration.class,
        OutboxEventPublisher.class,
        MockAuditPublisherTestConfiguration.class,
        JwtStatementDomainService.class,
        JsonJwtDeserializer.class,
        DomainEventService.class,
        DataJpaTestKafkaConfiguration.class,
        DataJpaTestConfiguration.class,
        BusinessPartnerIdentityService.class,
        BusinessPartnerIdentityEventProcessor.class,
        AsyncTestConfig.class,
    }
)
@EnableConfigurationProperties(
    {
        IssuerJwtProperties.class,
        IssuerTrustRootProperties.class,
        TrustOnboardingTaskProperties.class,
        DefaultIdentityProperties.class,
    }
)
class BusinessPartnerIdentityServiceIT {

    private static final String DID_A = "did:tdw:untrust-test:a";
    private static final String DID_B = "did:tdw:untrust-test:b";

    @MockitoBean
    IdentifierApi identifierApi;

    @MockitoBean
    private TrustOnboardingSubmissionApi trustOnboardingSubmissionApi;

    @Autowired
    private BusinessPartnerIdentityService businessPartnerIdentityService;

    @Autowired
    private BusinessPartnerIdentityEventProcessor businessPartnerIdentityEventProcessor;

    @Autowired
    private TestRepositories repos;

    @MockitoBean // mocked so we don't need to bootstrap kafka (reduce pipeline time)
    private OutboxEventPublisher outboxEventPublisher;

    @Autowired
    private AuditPublisher auditPublisher;

    @Autowired
    private AsyncTestConfig asyncTestConfig;

    private static BusinessPartnerIdentity identity(UUID partnerId) {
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
        asyncTestConfig.waitForAsyncOperationsFinished();
        reset(outboxEventPublisher, auditPublisher);
        repos.protectedIssuanceAuthorization.deleteAllInBatch();
        repos.protectedIssuanceEntry.deleteAllInBatch();
        repos.businessPartnerIdentity.deleteAllInBatch();
        repos.protectedVerification.deleteAllInBatch();
        repos.trustStatementPartnerLink.deleteAllInBatch();
        repos.domainEventLog.deleteAllInBatch();
        repos.statement.deleteAllInBatch();
    }

    @Test
    void activate_persistsAndEmitsEvent() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.DEACTIVATED)
        );
        repos.commit();
        businessPartnerIdentityService.activate(bpi.getId());
        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.ACTIVE);
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityActivatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityActivatedEvent(captor.capture());
        assertThat(captor.getValue().getPayload().getBusinessPartnerIdentityId()).isEqualTo(bpi.getId());
    }

    @Test
    void deactivate_persistsAndEmitsEvent() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        businessPartnerIdentityService.deactivate(bpi.getId());
        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityDeactivatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(captor.capture());
        assertThat(captor.getValue().getPayload().getBusinessPartnerIdentityId()).isEqualTo(bpi.getId());
    }

    @Test
    void issueTrustStatements_createsStatementsAndUpdatesEntity() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        // add a PVA
        var pva = new ProtectedVerificationAuthorization(
            UUID.randomUUID(),
            bpi.getId(),
            ProtectedVerificationField.AHV_NUMBER
        );
        repos.protectedVerification.save(pva);
        repos.commit();
        businessPartnerIdentityService.issueTrustStatements(bpi.getId());
        // three partner links should exist (V1, V2, PVA V2)
        var links = repos.trustStatementPartnerLink.findAll();

        assertThat(links)
            .hasSize(2)
            .allMatch(l -> l.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE)
            .extracting(TrustStatementPartnerLink::getType)
            .containsExactlyInAnyOrder(
                TrustStatementPartnerLinkType.TRUST_STATEMENT_IDENTITY_V2,
                TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2
            );
        // registry statements stored
        var statements = repos.statement.findAll();
        assertThat(statements)
            .hasSize(2) // TRUST_STATEMENT_IDENTITY_V1 is not found in statements repository
            .extracting(Statement::getType)
            .containsExactlyInAnyOrder(
                ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementType.IDENTITY_TRUST_STATEMENT_V2,
                ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementType.PROTECTED_VERIFICATION_AUTHORIZATION_TRUST_STATEMENT_V2
            );
        var refreshed = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(refreshed.getLastIssuanceAt()).isCloseTo(Instant.now(), within(ofSeconds(2)));
    }

    /**
     * The job picks up an identity whose validity runs out today and deactivates it. Guards the boundary: with the
     * previous strict comparison it was only caught on the following run.
     */
    @Test
    void expiryJob_identityExpiringToday_isDeactivated() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.businessPartnerIdentityValidUntilToday()
        );
        repos.commit();

        var selected = businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsToDeactivate();
        assertThat(selected).contains(bpi.getId());
        businessPartnerIdentityService.deactivate(bpi.getId());

        assertThat(repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow().getStatus()).isEqualTo(
            BusinessPartnerIdentityStatus.DEACTIVATED
        );
    }

    /**
     * A deliberate deactivation by an operator works on an identity that is neither expired nor inactive - the expiry
     * date is not a precondition for it.
     */
    @Test
    void manualDeactivation_ofAValidIdentity_stillWorks() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        assertThat(bpi.getValidUntil()).isAfter(Instant.now());

        businessPartnerIdentityService.deactivate(bpi.getId());

        assertThat(repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow().getStatus()).isEqualTo(
            BusinessPartnerIdentityStatus.DEACTIVATED
        );
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(any());
    }

    /**
     * A deactivation concerns exactly one identity: a second trusted partner keeps its statements.
     */
    @Test
    void deactivationEvent_revokesOnlyTheStatementsOfTheDeactivatedIdentity() {
        // given two trusted identities, each with really issued statements
        var toDeactivate = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        var untouched = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        businessPartnerIdentityService.issueTrustStatements(toDeactivate.getId());
        businessPartnerIdentityService.issueTrustStatements(untouched.getId());
        assertThat(linksOf(untouched.getId())).isNotEmpty();
        assertThat(linksOf(toDeactivate.getId())).isNotEmpty();

        // when one of them is deactivated and the event is processed
        businessPartnerIdentityService.deactivate(toDeactivate.getId());
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityDeactivatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(captor.capture());
        businessPartnerIdentityEventProcessor.processTiBusinessPartnerIdentityDeactivatedEvent(captor.getValue());

        // then only its own statements are revoked
        assertThat(linksOf(toDeactivate.getId()))
            .as("the statements of the deactivated identity are revoked")
            .noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        assertThat(linksOf(untouched.getId()))
            .as("the statements of an unrelated partner are untouched")
            .isNotEmpty()
            .allMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
    }

    private List<TrustStatementPartnerLink> linksOf(UUID partnerId) {
        return repos.trustStatementPartnerLink
            .findAll()
            .stream()
            .filter(link -> partnerId.equals(link.getPartnerId()))
            .toList();
    }

    /**
     * A deactivated identity has its statements revoked.
     */
    @Test
    void deactivationEvent_identityStillDeactivated_revokesTheStatements() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        businessPartnerIdentityService.issueTrustStatements(bpi.getId());

        businessPartnerIdentityService.deactivate(bpi.getId());
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityDeactivatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(captor.capture());

        businessPartnerIdentityEventProcessor.processTiBusinessPartnerIdentityDeactivatedEvent(captor.getValue());

        assertThat(repos.trustStatementPartnerLink.findAll())
            .as("a deactivated identity has its statements revoked")
            .isNotEmpty()
            .noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
    }

    @Test
    void expiredIdentityAfterRejection_isDeactivatedAndItsTrustStatementsAreRevoked() {
        // given an identity that still has its original validity and real trust statements. Issued first and expired
        // afterwards, because a statement cannot be issued with a validity that has already run out.
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        businessPartnerIdentityService.issueTrustStatements(bpi.getId());
        assertThat(repos.trustStatementPartnerLink.findAll())
            .isNotEmpty()
            .allMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);

        // and the original expiry date has passed - the point a rejected mandatory profile change leaves it at
        var toExpire = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        toExpire.activate(Period.ofDays(0)); // validUntil = start of today
        repos.businessPartnerIdentity.saveAndFlush(toExpire);

        // when the expiry job runs
        var identityIdsToDeactivate = businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsToDeactivate();
        assertThat(identityIdsToDeactivate).contains(bpi.getId());
        identityIdsToDeactivate.forEach(businessPartnerIdentityService::deactivate);

        // and the resulting event is consumed
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityDeactivatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(captor.capture());
        businessPartnerIdentityEventProcessor.processTiBusinessPartnerIdentityDeactivatedEvent(captor.getValue());

        // then the identity is deactivated and none of its statements is active any more
        assertThat(repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow().getStatus()).isEqualTo(
            BusinessPartnerIdentityStatus.DEACTIVATED
        );
        assertThat(repos.trustStatementPartnerLink.findAll())
            .as("the trust statements are revoked once the original expiry date has passed")
            .isNotEmpty()
            .noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
    }

    @Test
    void addProtectedVerificationAuthorization_persistsAndEmitsEvents() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        var request = new ProtectedVerificationAuthorizationRequestDto(bpi.getId(), AuthorizableFieldDto.AHV_NUMBER);
        var dto = businessPartnerIdentityService.addProtectedVerificationAuthorization(request);
        // persistence
        var pvas = repos.protectedVerification.findAllByBusinessPartnerIdentityId(bpi.getId());
        assertThat(pvas).hasSize(1);
        assertThat(pvas.getFirst().getProtectedVerificationField()).isEqualTo(ProtectedVerificationField.AHV_NUMBER);
        // domain event logged
        var events = repos.domainEventLog.findAll();
        assertThat(events).hasSize(1);
        assertThat(events.getFirst().getEventType()).isEqualTo(PROTECTED_VERIFICATION_AUTHORIZATION_ADDED);
        assertThat(events.getFirst().getBusinessPartnerId()).isEqualTo(bpi.getId());
        // BPI update event emitted
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityUpdatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(captor.capture());
        assertThat(captor.getValue().getPayload().getBusinessPartnerIdentityId()).isEqualTo(bpi.getId());
        // dto matches persisted entity
        assertThat(dto.id()).isEqualTo(pvas.getFirst().getId());
    }

    @Test
    void removeProtectedVerificationAuthorization_deletesAndEmitsUpdateEvent() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        var pva = repos.protectedVerification.save(
            new ProtectedVerificationAuthorization(
                UUID.randomUUID(),
                bpi.getId(),
                ProtectedVerificationField.AHV_NUMBER
            )
        );
        repos.commit();
        businessPartnerIdentityService.removeProtectedVerificationAuthorization(pva.getId());
        var remaining = repos.protectedVerification.findAllByBusinessPartnerIdentityId(bpi.getId());
        assertThat(remaining).isEmpty();
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityUpdatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(captor.capture());
        assertThat(captor.getValue().getPayload().getBusinessPartnerIdentityId()).isEqualTo(bpi.getId());
    }

    @Test
    void sync_emitsUpdateEvent() {
        var bpi = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        businessPartnerIdentityService.sync(bpi.getId());
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityUpdatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(captor.capture());
        assertThat(captor.getValue().getPayload().getBusinessPartnerIdentityId()).isEqualTo(bpi.getId());
    }

    @Test
    void syncAll_emitsUpdateEvent() {
        var bpi1 = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        var bpi2 = repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();

        businessPartnerIdentityService.syncAll();

        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityUpdatedEvent.class);
        verify(outboxEventPublisher, times(2)).publishBusinessPartnerIdentityUpdatedEvent(captor.capture());
        assertThat(captor.getAllValues())
            .extracting(event -> event.getPayload().getBusinessPartnerIdentityId())
            .containsExactlyInAnyOrder(bpi1.getId(), bpi2.getId());
    }

    @Test
    void getBusinessPartnerIdentities_filtersByCreatedBy() {
        repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity(BusinessPartnerIdentityStatus.ACTIVE)
        );
        repos.commit();
        var filter = new BusinessPartnerIdentityFilterDto(null, null, "TestUser");
        var page = businessPartnerIdentityService.getBusinessPartnerIdentities(filter, PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    void deactivateExpiredBusinessPartnerIdentities_deactivateOlderValidUntil() {
        var bpi = BusinessPartnerIdentityTestData.businessPartnerIdentityValidUntilYesterday();
        repos.businessPartnerIdentity.save(bpi);
        repos.commit();

        var identityIdsToDeactivate = businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsToDeactivate();
        identityIdsToDeactivate.forEach(identityId -> businessPartnerIdentityService.deactivate(identityId));

        var updatedBpi = repos.businessPartnerIdentity.findById(bpi.getId()).orElse(null);
        assertThat(updatedBpi).isNotNull();
        assertThat(updatedBpi.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityDeactivatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(captor.capture());
    }

    /**
     * An identity is activated with a midnight-aligned validUntil, so one that expires today sits exactly on the
     * boundary. Comparing against the start of the current day skipped it until the job ran again the next day,
     * leaving the organization trusted for a day it no longer paid for.
     */
    @Test
    void deactivateExpiredBusinessPartnerIdentities_deactivateValidUntilToday() {
        var bpi = BusinessPartnerIdentityTestData.businessPartnerIdentityValidUntilToday();
        repos.businessPartnerIdentity.save(bpi);
        repos.commit();

        var identityIdsToDeactivate = businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsToDeactivate();
        identityIdsToDeactivate.forEach(identityId -> businessPartnerIdentityService.deactivate(identityId));

        var updatedBpi = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(updatedBpi.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(any());
    }

    @Test
    void deactivateExpiredBusinessPartnerIdentities_DoNotDeactivateWhenNotActive() {
        var bpi = BusinessPartnerIdentityTestData.businessPartnerIdentityValidUntilYesterday(
            BusinessPartnerIdentityStatus.DEACTIVATED
        );
        repos.businessPartnerIdentity.save(bpi);
        repos.commit();

        var identityIdsToDeactivate = businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsToDeactivate();
        identityIdsToDeactivate.forEach(identityId -> businessPartnerIdentityService.deactivate(identityId));

        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityDeactivatedEvent(any());
    }

    @Test
    void deactivateExpiredBusinessPartnerIdentities_DoNotDeactivateWhenValidUntilIsNotReached() {
        var bpi = BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity();
        repos.businessPartnerIdentity.save(bpi);
        repos.commit();

        var identityIdsToDeactivate = businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsToDeactivate();
        identityIdsToDeactivate.forEach(identityId -> businessPartnerIdentityService.deactivate(identityId));

        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityDeactivatedEvent(any());
    }

    @Test
    void renewTrustStatementsOfBusinessPartnerIdentities_isRenewed() {
        repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.businessPartnerIdentityLastIssuance7MonthsAgo()
        );
        repos.commit();

        var identityIdsToRenew =
            businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsWithTrustStatementToRenew();
        identityIdsToRenew.forEach(identityId -> businessPartnerIdentityService.renewTrustStatements(identityId));

        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityUpdatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(captor.capture());
    }

    @Test
    void renewTrustStatementsOfBusinessPartnerIdentities_deactivatedIsNotRenewed() {
        repos.businessPartnerIdentity.save(
            BusinessPartnerIdentityTestData.businessPartnerIdentityLastIssuance7MonthsAgo(
                BusinessPartnerIdentityStatus.DEACTIVATED
            )
        );
        repos.commit();

        var identityIdsToRenew =
            businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsWithTrustStatementToRenew();
        identityIdsToRenew.forEach(identityId -> businessPartnerIdentityService.renewTrustStatements(identityId));

        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityUpdatedEvent(any());
    }

    @Test
    void renewTrustStatementsOfBusinessPartnerIdentities_doesNothingWhenRefreshPeriodIsNotReached() {
        repos.businessPartnerIdentity.save(BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity());
        repos.commit();

        var identityIdsToRenew =
            businessPartnerIdentityService.findAllBusinessPartnerIdentityIdsWithTrustStatementToRenew();
        identityIdsToRenew.forEach(identityId -> businessPartnerIdentityService.renewTrustStatements(identityId));

        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityUpdatedEvent(any());
    }

    @Test
    void hardDeleteByPartnerId_deletesTheIdentityAndItsVerificationAuthorizationsWithAudit() {
        var partnerId = UUID.randomUUID();
        var otherPartnerId = UUID.randomUUID();
        repos.businessPartnerIdentity.saveAndFlush(identity(partnerId));
        repos.businessPartnerIdentity.saveAndFlush(identity(otherPartnerId));
        repos.protectedVerification.saveAndFlush(
            new ProtectedVerificationAuthorization(UUID.randomUUID(), partnerId, ProtectedVerificationField.AHV_NUMBER)
        );
        var otherAuthorization = repos.protectedVerification.saveAndFlush(
            new ProtectedVerificationAuthorization(
                UUID.randomUUID(),
                otherPartnerId,
                ProtectedVerificationField.AHV_NUMBER
            )
        );

        businessPartnerIdentityService.hardDeleteByPartnerId(partnerId);

        assertThat(repos.businessPartnerIdentity.findById(partnerId)).isEmpty();
        assertThat(repos.businessPartnerIdentity.findById(otherPartnerId)).isPresent();
        assertThat(repos.protectedVerification.findAll()).containsExactly(otherAuthorization);
        verify(auditPublisher).businessPartnerIdentityDeleted(eq(partnerId.toString()), anyLong(), anyString());

        businessPartnerIdentityService.hardDeleteByPartnerId(partnerId);

        verify(auditPublisher, times(1)).businessPartnerIdentityDeleted(anyString(), anyLong(), anyString());
    }

    @Test
    void untrustIdentifier_oneOfTwoDids_revokesOnlyItsStatementsAndKeepsTheIdentityActive() {
        // given a trusted partner with two DIDs, a PVA and a PIA, all of them really issued
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();

        // when the trust of one DID is removed
        businessPartnerIdentityService.untrustIdentifier(bpi.getId(), DID_A, "Tergum Ops");

        // then all statements of that DID are revoked, those of the other DID are untouched
        assertThat(linksOfSubject(DID_A))
            .extracting(TrustStatementPartnerLink::getType)
            .containsExactlyInAnyOrder(
                TrustStatementPartnerLinkType.TRUST_STATEMENT_IDENTITY_V2,
                TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2,
                TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_ISSUANCE_AUTHORIZATION_V2
            );
        assertThat(linksOfSubject(DID_A)).allMatch(
            link -> link.getStatus() == TrustStatementPartnerLinkStatus.INACTIVE
        );
        assertThat(linksOfSubject(DID_B))
            .hasSize(3)
            .allMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);

        // and the identity stays active without the DID, which is therefore no longer issued
        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.ACTIVE);
        assertThat(persisted.getTrustedIdentifier()).containsExactly(DID_B);
        businessPartnerIdentityService.issueTrustStatements(bpi.getId());
        assertThat(linksOfSubject(DID_A)).noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);

        // and the core business service learns about the remaining DID, without a deactivation
        var captor = ArgumentCaptor.forClass(TiBusinessPartnerIdentityUpdatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(captor.capture());
        assertThat(captor.getValue().getPayload().getTrustedIdentifier()).containsExactly(DID_B);
        assertThat(captor.getValue().getPayload().getVersion()).isEqualTo(persisted.getVersion());
        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityDeactivatedEvent(any());

        // and the removal is in the history
        assertThat(repos.domainEventLog.findAll())
            .filteredOn(event -> event.getEventType() == TRUSTED_IDENTIFIER_REMOVED)
            .singleElement()
            .satisfies(event -> {
                assertThat(event.getBusinessPartnerId()).isEqualTo(bpi.getId());
                assertThat(event.getTrustedIdentifier()).isEqualTo(DID_A);
                assertThat(event.getTriggeredBy()).isEqualTo("Tergum Ops");
            });
    }

    @Test
    void untrustIdentifier_lastDid_deactivatesTheIdentity() {
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();
        businessPartnerIdentityService.untrustIdentifier(bpi.getId(), DID_A, "Tergum Ops");
        reset(outboxEventPublisher);

        businessPartnerIdentityService.untrustIdentifier(bpi.getId(), DID_B, "Tergum Ops");

        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        assertThat(persisted.getTrustedIdentifier()).isEmpty();
        assertThat(linksOf(bpi.getId())).noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        verifyUntrustedAllEventsArePublished(bpi.getId());
    }

    @Test
    void untrustAllIdentifiers_revokesAllStatementsDeactivatesAndKeepsTheAuthorizations() {
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();

        businessPartnerIdentityService.untrustAllIdentifiers(bpi.getId(), "Tergum Ops");

        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        assertThat(persisted.getTrustedIdentifier()).isEmpty();
        assertThat(linksOf(bpi.getId()))
            .hasSize(6)
            .noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        assertThat(repos.protectedVerification.findAllByBusinessPartnerIdentityId(bpi.getId())).hasSize(1);
        assertThat(repos.protectedIssuanceAuthorization.findAllByBusinessPartnerIdentityId(bpi.getId())).hasSize(1);
        assertThat(repos.domainEventLog.findAll())
            .filteredOn(event -> event.getEventType() == TRUSTED_IDENTIFIER_REMOVED)
            .extracting(DomainEventLog::getTrustedIdentifier)
            .containsExactlyInAnyOrder(DID_A, DID_B);
        verifyUntrustedAllEventsArePublished(bpi.getId());
    }

    @Test
    void untrustIdentifier_didNotTrusted_isRefusedAndChangesNothing() {
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();

        assertThatThrownBy(() -> businessPartnerIdentityService.untrustIdentifier(bpi.getId(), "did:unknown", "Ops"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("did:unknown");

        assertThat(repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow().getTrustedIdentifier()).hasSize(2);
        assertThat(linksOf(bpi.getId())).allMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityUpdatedEvent(any());
    }

    @Test
    void untrustIdentifier_unknownPartner_isRefused() {
        var unknownPartnerId = UUID.randomUUID();

        assertThatThrownBy(() ->
            businessPartnerIdentityService.untrustIdentifier(unknownPartnerId, DID_A, "Ops")
        ).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() ->
            businessPartnerIdentityService.untrustAllIdentifiers(unknownPartnerId, "Ops")
        ).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void untrustAllIdentifiers_noTrustedDid_isRefused() {
        var bpi = repos.businessPartnerIdentity.save(identity(UUID.randomUUID()));
        repos.commit();

        assertThatThrownBy(() -> businessPartnerIdentityService.untrustAllIdentifiers(bpi.getId(), "Ops")).isInstanceOf(
            IllegalArgumentException.class
        );
        verifyNoInteractions(outboxEventPublisher);
    }

    @Test
    void removeProtectedVerificationAuthorization_revokesThePvaStatementsOfAllDidsAndWritesHistory() {
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();
        var pva = repos.protectedVerification.findAllByBusinessPartnerIdentityId(bpi.getId()).getFirst();

        businessPartnerIdentityService.removeProtectedVerificationAuthorization(pva.getId());

        assertThat(linksOf(bpi.getId()))
            .filteredOn(
                link ->
                    link.getType() ==
                    TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2
            )
            .hasSize(2)
            .allMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.INACTIVE);
        assertThat(linksOf(bpi.getId()))
            .as("the identity and protected issuance statements stay valid")
            .filteredOn(
                link ->
                    link.getType() !=
                    TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2
            )
            .hasSize(4)
            .allMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        assertThat(repos.domainEventLog.findAll())
            .filteredOn(event -> event.getEventType() == PROTECTED_VERIFICATION_AUTHORIZATION_REMOVED)
            .singleElement()
            .satisfies(event -> {
                assertThat(event.getProtectedVerificationAuthorizationId()).isEqualTo(pva.getId());
                assertThat(event.getBusinessPartnerId()).isEqualTo(bpi.getId());
            });
    }

    @Test
    void untrustIdentifier_revokesLegacyStatementsWithoutPartnerButNotThoseOfAnotherPartner() {
        // given the PVA statement of DID_A predates partner_id, and its identity statement belongs to another
        // partner that uses the same DID
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();
        var legacyLink = linkOfSubjectAndType(
            DID_A,
            TrustStatementPartnerLinkType.TRUST_STATEMENT_PROTECTED_VERIFICATION_AUTHORIZATION_V2
        );
        ReflectionTestUtils.setField(legacyLink, "partnerId", null);
        repos.trustStatementPartnerLink.saveAndFlush(legacyLink);
        var otherPartnerLink = linkOfSubjectAndType(DID_A, TrustStatementPartnerLinkType.TRUST_STATEMENT_IDENTITY_V2);
        ReflectionTestUtils.setField(otherPartnerLink, "partnerId", UUID.randomUUID());
        repos.trustStatementPartnerLink.saveAndFlush(otherPartnerLink);

        // when
        businessPartnerIdentityService.untrustIdentifier(bpi.getId(), DID_A, "Tergum Ops");

        // then the legacy statement is revoked, the statement of the other partner stays active
        assertThat(repos.trustStatementPartnerLink.findById(legacyLink.getId()).orElseThrow().getStatus()).isEqualTo(
            TrustStatementPartnerLinkStatus.INACTIVE
        );
        assertThat(
            repos.trustStatementPartnerLink.findById(otherPartnerLink.getId()).orElseThrow().getStatus()
        ).isEqualTo(TrustStatementPartnerLinkStatus.ACTIVE);
    }

    @Test
    void untrustIdentifier_lastDidOfAnAlreadyDeactivatedIdentity_publishesNoSecondDeactivation() {
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();
        businessPartnerIdentityService.deactivate(bpi.getId());
        reset(outboxEventPublisher);

        businessPartnerIdentityService.untrustIdentifier(bpi.getId(), DID_A, "Tergum Ops");
        businessPartnerIdentityService.untrustIdentifier(bpi.getId(), DID_B, "Tergum Ops");

        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        assertThat(persisted.getTrustedIdentifier()).isEmpty();
        assertThat(linksOf(bpi.getId())).noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        verify(outboxEventPublisher, times(2)).publishBusinessPartnerIdentityUpdatedEvent(any());
        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityDeactivatedEvent(any());
    }

    @Test
    void untrustAllIdentifiers_alreadyDeactivatedIdentity_publishesNoSecondDeactivation() {
        var bpi = givenIssuedPartnerWithTwoDidsAndAuthorizations();
        businessPartnerIdentityService.deactivate(bpi.getId());
        reset(outboxEventPublisher);

        businessPartnerIdentityService.untrustAllIdentifiers(bpi.getId(), "Tergum Ops");

        assertThat(repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow().getTrustedIdentifier()).isEmpty();
        assertThat(linksOf(bpi.getId())).noneMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(any());
        verify(outboxEventPublisher, never()).publishBusinessPartnerIdentityDeactivatedEvent(any());
    }

    /**
     * A trusted partner with two DIDs, a protected verification and a protected issuance authorization, whose
     * statements (identity, PVA and PIA - three per DID) are really issued.
     */
    private BusinessPartnerIdentity givenIssuedPartnerWithTwoDidsAndAuthorizations() {
        var bpi = repos.businessPartnerIdentity.save(
            new BusinessPartnerIdentity(
                UUID.randomUUID(),
                BusinessPartnerIdentityTestData.BUSINESS_PARTNER_NAME,
                Instant.now(),
                "CHE-123-456-789",
                false,
                "de-CH",
                BusinessPartnerIdentityStatus.ACTIVE,
                false,
                Instant.now().plus(Period.ofDays(365 * 3)),
                null,
                Set.of(DID_A, DID_B)
            )
        );
        repos.protectedVerification.save(
            new ProtectedVerificationAuthorization(
                UUID.randomUUID(),
                bpi.getId(),
                ProtectedVerificationField.AHV_NUMBER
            )
        );
        var entry = repos.protectedIssuanceEntry.save(
            new ProtectedIssuanceEntry(
                UUID.randomUUID(),
                "urn:vct:untrust-test",
                Instant.now(),
                BusinessPartnerIdentityTestData.BUSINESS_PARTNER_NAME
            )
        );
        repos.protectedIssuanceAuthorization.save(
            new ProtectedIssuanceAuthorization(UUID.randomUUID(), bpi.getId(), entry.getId(), null)
        );
        repos.commit();

        businessPartnerIdentityService.issueTrustStatements(bpi.getId());
        assertThat(linksOf(bpi.getId()))
            .hasSize(6)
            .allMatch(link -> link.getStatus() == TrustStatementPartnerLinkStatus.ACTIVE);
        return bpi;
    }

    private TrustStatementPartnerLink linkOfSubjectAndType(String subject, TrustStatementPartnerLinkType type) {
        return linksOfSubject(subject)
            .stream()
            .filter(link -> link.getType() == type)
            .findFirst()
            .orElseThrow();
    }

    private List<TrustStatementPartnerLink> linksOfSubject(String subject) {
        return repos.trustStatementPartnerLink
            .findAll()
            .stream()
            .filter(link -> subject.equals(link.getSubject()))
            .toList();
    }

    private void verifyUntrustedAllEventsArePublished(UUID partnerId) {
        var updated = ArgumentCaptor.forClass(TiBusinessPartnerIdentityUpdatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(updated.capture());
        assertThat(updated.getValue().getPayload().getTrustedIdentifier()).isEmpty();
        assertThat(updated.getValue().getPayload().getStatus().name()).isEqualTo("DEACTIVATED");
        var deactivated = ArgumentCaptor.forClass(TiBusinessPartnerIdentityDeactivatedEvent.class);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(deactivated.capture());
        assertThat(deactivated.getValue().getPayload().getBusinessPartnerIdentityId()).isEqualTo(partnerId);
    }
}
