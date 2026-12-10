package ch.admin.bj.swiyu.trust.management.test;

import static org.mockito.Mockito.mock;

import ch.admin.bit.jeap.starter.db.config.FlywayMigrationConfiguration;
import ch.admin.bj.swiyu.trust.management.modules.common.registry.RegistryProperties;
import ch.admin.bj.swiyu.trust.management.modules.common.registry.VcSchemaUrlValidator;
import ch.admin.bj.swiyu.trust.management.modules.management.config.issuer.IssuerJwtConfig;
import ch.admin.bj.swiyu.trust.management.modules.management.config.issuer.IssuerJwtProperties;
import ch.admin.bj.swiyu.trust.management.modules.management.domain.registry.TrustRegistryClient;
import ch.admin.bj.swiyu.trust.management.modules.management.infrastructure.persistence.ManagementPersistenceConfig;
import ch.admin.bj.swiyu.trust.management.modules.registry.infrastructure.persistence.RegistryPersistenceConfig;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.json.AutoConfigureJson;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;

/**
 * Holds all necessary configurations for sliced @DataJpaTest integration tests which are common to all.
 */
@EnableJpaAuditing
@AutoConfigureJson
@Import(
    {
        FlywayMigrationConfiguration.class,
        RegistryPersistenceConfig.class,
        ManagementPersistenceConfig.class,
        VcSchemaUrlValidator.class,
        IssuerJwtConfig.class,
        IssuerJwtTestConfig.class,
        TestRepositories.class,
    }
)
@EnableConfigurationProperties({ RegistryProperties.class, IssuerJwtProperties.class })
public class DataJpaTestConfiguration {

    @Bean
    public ThreadPoolTaskExecutor defaultSpringBootAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.initialize();
        return executor;
    }

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.of("TestUser");
    }

    @Bean
    public TrustRegistryClient trustRegistryClient(VcSchemaUrlValidator vcSchemaUrlValidator) {
        return new TrustRegistryClient(mock(RestClient.class), vcSchemaUrlValidator);
    }

    @Bean
    public TransactionTemplate transactionTemplate(
        @Qualifier("managementTransactionManager") PlatformTransactionManager transactionManager
    ) {
        return new TransactionTemplate(transactionManager);
    }
}
