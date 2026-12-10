package ch.admin.bj.swiyu.trust.management.modules.jobs.service;

import static ch.admin.bj.swiyu.trust.management.test.TrustStatementPartnerLinkTestData.generateIdTs;
import static org.assertj.core.api.Assertions.assertThat;

import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLink;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.TrustStatementPartnerLinkRepository;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.Statement;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementRepository;
import ch.admin.bj.swiyu.trust.management.modules.registry.domain.StatementType;
import ch.admin.bj.swiyu.trust.management.test.DataJpaTestConfiguration;
import ch.admin.bj.swiyu.trust.management.test.PostgreSQLContainerInitializer;
import ch.admin.bj.swiyu.trust.management.test.TestRepositories;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ContextConfiguration(initializers = PostgreSQLContainerInitializer.class)
@DataJpaTest
@Import({ LostStatementsIdentificationService.class, DataJpaTestConfiguration.class })
@ActiveProfiles("test")
class LostStatementsIdentificationServiceIT {

    @Autowired
    private LostStatementsIdentificationService lostStatementsIdentificationService;

    @Autowired
    private StatementRepository statementRepository;

    @Autowired
    private TrustStatementPartnerLinkRepository trustStatementPartnerLinkRepository;

    @Autowired
    private TestRepositories testRepositories;

    @BeforeEach
    void setUp() {
        statementRepository.deleteAllInBatch();
        trustStatementPartnerLinkRepository.deleteAllInBatch();
    }

    private Statement persistStatement(UUID id, boolean isActiveInStatuslist, boolean isSoftDeleted) {
        return statementRepository.save(
            new Statement(
                id,
                isSoftDeleted,
                isActiveInStatuslist,
                "serialized-jwt",
                null,
                StatementType.IDENTITY_TRUST_STATEMENT_V2
            )
        );
    }

    private TrustStatementPartnerLink generatePartnerLink() {
        var partnerLink = generateIdTs(testRepositories.generateStatusListEntry());
        return trustStatementPartnerLinkRepository.save(partnerLink);
    }

    private boolean isSoftDeleted(UUID statementId) {
        return statementRepository.findById(statementId).orElseThrow().isSoftDeleted();
    }

    @Test
    void resolveV2Statements_softDeletesStatementMissingInManagementDatabase() {
        // GIVEN
        var partnerLink = generatePartnerLink();
        var lostStatement = persistStatement(UUID.randomUUID(), true, false);
        var knownStatement = persistStatement(partnerLink.getId(), true, false);

        // WHEN
        var modifiedCount = lostStatementsIdentificationService.resolveV2Statements();

        // THEN
        assertThat(modifiedCount).isEqualTo(1);
        assertThat(isSoftDeleted(lostStatement.getId())).isTrue();
        assertThat(isSoftDeleted(knownStatement.getId())).isFalse();
    }

    @Test
    void resolveV2Statements_ignoresStatementsInactiveInStatuslistOrAlreadySoftDeleted() {
        // GIVEN
        var inactiveStatement = persistStatement(UUID.randomUUID(), false, false);
        var softDeletedStatement = persistStatement(UUID.randomUUID(), true, true);

        // WHEN
        var modifiedCount = lostStatementsIdentificationService.resolveV2Statements();

        // THEN
        assertThat(modifiedCount).isZero();
        assertThat(isSoftDeleted(inactiveStatement.getId())).isFalse();
        assertThat(isSoftDeleted(softDeletedStatement.getId())).isTrue();
    }
}
