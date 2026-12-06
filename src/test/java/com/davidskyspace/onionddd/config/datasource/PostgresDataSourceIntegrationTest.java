package com.davidskyspace.onionddd.config.datasource;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.davidskyspace.onionddd.domain.model.entity.User;
import com.davidskyspace.onionddd.domain.repository.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the "postgres" profile's {@code PostgresDataSourceConfig} bean actually
 * connects and persists against a real PostgreSQL instance. Requires a local Docker
 * daemon. Tagged {@code integration} and excluded from the default {@code mvn test}
 * run (see {@code maven-surefire-plugin}'s {@code excludedGroups} in {@code pom.xml}).
 * Run it explicitly with: {@code mvn test -Dgroups=integration}.
 */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("postgres")
@Testcontainers
class PostgresDataSourceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    void persistsAndReadsUserFromRealPostgres() {
        User saved = userRepository.save(new User(null, "pg-user", "secret", "pg-user@example.com"));

        assertThat(userRepository.findById(saved.getId())).isPresent();
    }
}
