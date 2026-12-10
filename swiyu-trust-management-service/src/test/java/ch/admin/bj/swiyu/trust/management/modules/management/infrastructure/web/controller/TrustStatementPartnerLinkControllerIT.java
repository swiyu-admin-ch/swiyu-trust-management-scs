package ch.admin.bj.swiyu.trust.management.modules.management.infrastructure.web.controller;

import static ch.admin.bj.swiyu.trust.management.modules.common.auth.UserRole.Names.EDITOR;
import static ch.admin.bj.swiyu.trust.management.modules.common.auth.UserRole.Names.READER;
import static ch.admin.bj.swiyu.trust.management.modules.common.persistence.TransactionManagerNames.MANAGEMENT_TRANSACTION_MANAGER;
import static ch.admin.bj.swiyu.trust.management.test.TrustStatementPartnerLinkTestData.generateIdTs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import ch.admin.bit.jeap.security.test.WithJeapAuthenticationToken;
import ch.admin.bj.swiyu.trust.client.core.business.b2b.api.StatusB2BApi;
import ch.admin.bj.swiyu.trust.client.core.business.b2b.api.StatusB2BV2Api;
import ch.admin.bj.swiyu.trust.client.core.business.b2b.model.StatusListEntryCreationDtoDto;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.StatusListDomainService;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.Statement;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementType;
import ch.admin.bj.swiyu.trust.management.test.MockAuditPublisherTestConfiguration;
import ch.admin.bj.swiyu.trust.management.test.PostgreSQLContainerInitializer;
import ch.admin.bj.swiyu.trust.management.test.TestRepositories;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.ObjectMapper;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ContextConfiguration(initializers = PostgreSQLContainerInitializer.class)
@Import(MockAuditPublisherTestConfiguration.class)
class TrustStatementPartnerLinkControllerIT {

    @Autowired
    private StatusListDomainService statusListDomainService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvcTester mockMvcTester = MockMvcTester.of();

    @MockitoBean
    private StatusB2BApi statusB2BApi;

    @MockitoBean
    private StatusB2BV2Api statusB2BV2Api;

    @Autowired
    private TestRepositories testRepositories;

    @BeforeEach
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    void setUp() {
        testRepositories.trustStatementPartnerLink.deleteAllInBatch();

        when(statusB2BApi.createStatusListEntry(any())).thenAnswer(a -> {
            var ret = new StatusListEntryCreationDtoDto();
            ret.setId(UUID.randomUUID());
            ret.setStatusRegistryUrl("http://status.test.local/" + ret.getId());
            return ret;
        });
    }

    @Test
    @Transactional(transactionManager = MANAGEMENT_TRANSACTION_MANAGER)
    @WithJeapAuthenticationToken(userRoles = { READER })
    void getPartnerLinks() {
        // Given
        testRepositories.trustStatementPartnerLink.saveAllAndFlush(
            List.of(
                generateIdTs(statusListDomainService.getNewStatusListEntry()),
                generateIdTs(statusListDomainService.getNewStatusListEntry())
            )
        );
        TestTransaction.flagForCommit();
        TestTransaction.end();

        // When
        var result = mockMvcTester.perform(get("/api/v1/trust-statement-partner-links/"));

        // Then
        assertThat(result).hasStatus(HttpStatus.OK);
        assertThat(result).bodyJson().extractingPath("$.page.totalElements").isEqualTo(2);
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { EDITOR })
    void deactivateSubmission() {
        // GIVEN
        var statement = generateIdTs(statusListDomainService.getNewStatusListEntry());
        testRepositories.trustStatementPartnerLink.save(statement);
        testRepositories.statement.save(
            new Statement(statement.getId(), false, true, "", null, StatementType.IDENTITY_TRUST_STATEMENT_V2)
        );

        // WHEN
        var result = mockMvcTester.perform(
            delete("/api/v1/trust-statement-partner-links/" + statement.getId())
                .content(
                    """
                    {
                      "reason": "testrun"
                    }"""
                )
                .contentType(MediaType.APPLICATION_JSON)
        );
        // THEN
        assertThat(result).hasStatus(HttpStatus.OK).bodyJson().extractingPath("$.status").isEqualTo("INACTIVE");
    }

    @Test
    @WithJeapAuthenticationToken(userRoles = { READER })
    void getSubmission_NotFound() {
        // GIVEN
        var id = UUID.randomUUID();

        // When
        var result = mockMvcTester.perform(
            MockMvcRequestBuilders.get("/api/v1/trust-statement-partner-links/" + id).contentType(
                MediaType.APPLICATION_JSON
            )
        );

        // Then
        result.assertThat().hasStatus(HttpStatus.NOT_FOUND);
    }
}
