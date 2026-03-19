package com.devsu.bank_accounts.integration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Base class for integration tests — Singleton Container Pattern.
 *
 * Containers are started ONCE in a static initializer block and live until JVM
 * shutdown (Testcontainers registers a shutdown hook automatically).
 * This prevents the containers from being stopped between test classes while
 * Spring's context cache still holds a reference to their mapped ports.
 */
@SpringBootTest
public abstract class AbstractIntegrationTest {

    /**
     * Activates JPA auditing in slice-test contexts (e.g. @DataJpaTest) where
     * Application.java is NOT loaded. For @SpringBootTest this class is not
     * imported since Application.java already carries @EnableJpaAuditing.
     */
    @TestConfiguration
    @EnableJpaAuditing
    public static class JpaAuditingTestConfig {
    }

    protected static final PostgreSQLContainer<?> postgres;
    protected static final KafkaContainer         kafka;
    protected static final GenericContainer<?>    redis;

    static {
        postgres = new PostgreSQLContainer<>("postgres:13")
                .withDatabaseName("bank_accounts")
                .withUsername("postgres")
                .withPassword("postgres");

        kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"));

        //noinspection resource
        redis = new GenericContainer<>("redis:7-alpine")
                .withExposedPorts(6379);

        postgres.start();
        kafka.start();
        redis.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url",          postgres::getJdbcUrl);
        registry.add("spring.datasource.username",     postgres::getUsername);
        registry.add("spring.datasource.password",     postgres::getPassword);
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.data.redis.host",         redis::getHost);
        registry.add("spring.data.redis.port",         () -> redis.getMappedPort(6379));
        registry.add("spring.flyway.baseline-on-migrate", () -> "true");
    }
}
