package com.carechoice.backend;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Verifies that the full CareChoice Spring Boot
 * application starts with an isolated PostgreSQL database.
 */
@SpringBootTest
@Testcontainers
class CarechoiceBackendApplicationTests {

    // JUnit/Testcontainers manages this container's lifecycle.
    @SuppressWarnings("resource")
    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("carechoice_context_test");

    /**
     * Point Spring Boot and Flyway to the temporary
     * PostgreSQL database instead of the development database.
     */
    @DynamicPropertySource
    static void configureDatabase(
            DynamicPropertyRegistry registry) {

        registry.add(
                "spring.datasource.url",
                POSTGRES::getJdbcUrl
        );

        registry.add(
                "spring.datasource.username",
                POSTGRES::getUsername
        );

        registry.add(
                "spring.datasource.password",
                POSTGRES::getPassword
        );

        registry.add(
                "spring.flyway.url",
                POSTGRES::getJdbcUrl
        );

        registry.add(
                "spring.flyway.user",
                POSTGRES::getUsername
        );

        registry.add(
                "spring.flyway.password",
                POSTGRES::getPassword
        );
    }

    /**
     * Confirm that Spring Boot initializes successfully.
     */
    @Test
    void contextLoads() {
        // Test passes when the application context loads.
    }
}
