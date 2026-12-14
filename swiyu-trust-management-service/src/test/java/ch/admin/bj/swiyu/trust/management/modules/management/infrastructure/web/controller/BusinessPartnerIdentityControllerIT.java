package ch.admin.bj.swiyu.trust.management.modules.management.infrastructure.web.controller;

import static ch.admin.bj.swiyu.trust.management.modules.common.auth.UserRole.Names.EDITOR;
import static ch.admin.bj.swiyu.trust.management.modules.common.auth.UserRole.Names.READER;
import static ch.admin.bj.swiyu.trust.management.test.BusinessPartnerIdentityTestData.newDefaultBusinessPartnerIdentity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.admin.bit.jeap.security.test.WithJeapAuthenticationToken;
import ch.admin.bj.swiyu.trust.management.modules.management.api.UntrustIdentifierRequestDto;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.BusinessPartnerIdentityStatus;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.publisher.OutboxEventPublisher;
import ch.admin.bj.swiyu.trust.management.test.PostgreSQLContainerInitializer;
import ch.admin.bj.swiyu.trust.management.test.RequestTestData;
import ch.admin.bj.swiyu.trust.management.test.TestRepositories;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.junit.jupiter.Testcontainers;

@ActiveProfiles("test")
@SpringBootTest
@EmbeddedKafka
@AutoConfigureMockMvc
@Testcontainers
@ContextConfiguration(initializers = PostgreSQLContainerInitializer.class)
class BusinessPartnerIdentityControllerIT {

    private static final String UNTRUST_IDENTIFIER = "/ui-api/v1/business-partner-identity/{id}/untrust-identifier";
    private static final String UNTRUST_ALL_IDENTIFIERS =
        "/ui-api/v1/business-partner-identity/{id}/untrust-all-identifiers";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestRepositories repos;

    @MockitoBean
    private OutboxEventPublisher outboxEventPublisher;

    @BeforeEach
    void setUp() {
        repos.protectedIssuanceAuthorization.deleteAllInBatch();
        repos.protectedVerification.deleteAllInBatch();
        repos.businessPartnerIdentity.deleteAllInBatch();
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { EDITOR })
    void untrustIdentifier_asEditor_removesTheDid() throws Exception {
        var bpi = repos.businessPartnerIdentity.saveAndFlush(newDefaultBusinessPartnerIdentity());
        var did = bpi.getTrustedIdentifier().iterator().next();

        untrustIdentifier(bpi.getId(), did).andExpect(status().isOk());

        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getTrustedIdentifier()).doesNotContain(did);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityUpdatedEvent(any());
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { EDITOR })
    void untrustIdentifier_didNotTrusted_isBadRequest() throws Exception {
        var bpi = repos.businessPartnerIdentity.saveAndFlush(newDefaultBusinessPartnerIdentity());

        untrustIdentifier(bpi.getId(), "did:unknown").andExpect(status().isBadRequest());

        verifyNoInteractions(outboxEventPublisher);
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { EDITOR })
    void untrustIdentifier_blankDid_isBadRequest() throws Exception {
        var bpi = repos.businessPartnerIdentity.saveAndFlush(newDefaultBusinessPartnerIdentity());

        untrustIdentifier(bpi.getId(), " ").andExpect(status().isBadRequest());
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { EDITOR })
    void untrustIdentifier_unknownPartner_isNotFound() throws Exception {
        untrustIdentifier(UUID.randomUUID(), "did:unknown").andExpect(status().isNotFound());
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { READER })
    void untrustIdentifier_asReader_isRefused() throws Exception {
        var bpi = repos.businessPartnerIdentity.saveAndFlush(newDefaultBusinessPartnerIdentity());
        var did = bpi.getTrustedIdentifier().iterator().next();

        untrustIdentifier(bpi.getId(), did).andExpect(status().isUnauthorized());

        assertThat(repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow().getTrustedIdentifier()).contains(
            did
        );
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { EDITOR })
    void untrustAllIdentifiers_asEditor_deactivatesTheIdentity() throws Exception {
        var bpi = repos.businessPartnerIdentity.saveAndFlush(newDefaultBusinessPartnerIdentity());

        mockMvc.perform(MockMvcRequestBuilders.post(UNTRUST_ALL_IDENTIFIERS, bpi.getId())).andExpect(status().isOk());

        var persisted = repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow();
        assertThat(persisted.getTrustedIdentifier()).isEmpty();
        assertThat(persisted.getStatus()).isEqualTo(BusinessPartnerIdentityStatus.DEACTIVATED);
        verify(outboxEventPublisher).publishBusinessPartnerIdentityDeactivatedEvent(any());
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { READER })
    void untrustAllIdentifiers_asReader_isRefused() throws Exception {
        var bpi = repos.businessPartnerIdentity.saveAndFlush(newDefaultBusinessPartnerIdentity());

        mockMvc
            .perform(MockMvcRequestBuilders.post(UNTRUST_ALL_IDENTIFIERS, bpi.getId()))
            .andExpect(status().isUnauthorized());

        assertThat(repos.businessPartnerIdentity.findById(bpi.getId()).orElseThrow().getStatus()).isEqualTo(
            BusinessPartnerIdentityStatus.ACTIVE
        );
    }

    private ResultActions untrustIdentifier(UUID businessPartnerIdentityId, String identifier) throws Exception {
        return mockMvc.perform(
            MockMvcRequestBuilders.post(UNTRUST_IDENTIFIER, businessPartnerIdentityId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(RequestTestData.objectMapper.writeValueAsString(new UntrustIdentifierRequestDto(identifier)))
        );
    }
}
