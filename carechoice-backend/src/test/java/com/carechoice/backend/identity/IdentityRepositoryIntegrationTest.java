package com.carechoice.backend.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.carechoice.backend.identity.Role.RoleName;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@DataJpaTest(showSql = false)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class IdentityRepositoryIntegrationTest {

    private static final String TEST_HASH = "synthetic-hash";

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18")
            .withDatabaseName("carechoice_identity_test");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.url", POSTGRES::getJdbcUrl);
        registry.add("spring.flyway.user", POSTGRES::getUsername);
        registry.add("spring.flyway.password", POSTGRES::getPassword);
    }

    @Autowired
    private AppUserRepository users;

    @Autowired
    private RoleRepository roles;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void findsAllFourSeededRolesByName() {
        assertThat(roles.findAll()).extracting(Role::getName)
                .containsExactlyInAnyOrder(RoleName.PATIENT, RoleName.DOCTOR,
                        RoleName.STAFF, RoleName.ADMIN);

        for (RoleName name : RoleName.values()) {
            assertThat(roles.existsByName(name)).isTrue();
            assertThat(roles.findByName(name)).map(Role::getName).contains(name);
        }
    }

    @Test
    void savesAndReloadsUserWithNormalizedEmailAndDefaults() {
        AppUser saved = users.saveAndFlush(new AppUser("  Student@Example.test  ", TEST_HASH));
        entityManager.clear();

        AppUser loaded = users.findByEmailIgnoreCase("student@example.test").orElseThrow();
        assertThat(loaded.getId()).isNotNull().isEqualTo(saved.getId());
        assertThat(loaded.getEmail()).isEqualTo("student@example.test");
        assertThat(loaded.isEnabled()).isTrue();
        assertThat(loaded.isEmailVerified()).isFalse();
        assertThat(loaded.getCreatedAt()).isNotNull();
        assertThat(loaded.getUpdatedAt()).isNotNull();
        assertThat(loaded.getLastLoginAt()).isNull();
    }

    @Test
    void looksUpEmailIgnoringCaseAndReportsMissingUsers() {
        AppUser saved = users.saveAndFlush(new AppUser("lookup@example.test", TEST_HASH));
        entityManager.clear();

        String mixedCase = "LookUp@EXAMPLE.test";
        assertThat(users.existsByEmailIgnoreCase(mixedCase)).isTrue();
        assertThat(users.findByEmailIgnoreCase(mixedCase)).map(AppUser::getId).contains(saved.getId());
        assertThat(users.existsByEmailIgnoreCase("missing@example.test")).isFalse();
        assertThat(users.findByEmailIgnoreCase("missing@example.test")).isEmpty();
    }

    @Test
    void rejectsDuplicateEmailIgnoringCaseAndOuterSpaces() {
        // Bypass AppUser normalization so PostgreSQL must apply LOWER(TRIM(email)).
        jdbc.update("INSERT INTO app_users (email, password_hash) VALUES (?, ?)",
                "  Duplicate@Example.test  ", TEST_HASH);

        AppUser duplicate = new AppUser("duplicate@example.test", TEST_HASH);
        assertThatThrownBy(() -> users.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uq_app_users_email");
    }

    @Test
    void persistsAndReloadsAnExistingPatientRole() {
        Role patient = roles.findByName(RoleName.PATIENT).orElseThrow();
        AppUser user = new AppUser("patient@example.test", TEST_HASH);
        user.addRole(patient);
        users.saveAndFlush(user);
        // Discard managed objects so the association must be read from PostgreSQL.
        entityManager.clear();

        AppUser loaded = users.findById(user.getId()).orElseThrow();
        assertThat(loaded.getRoles()).extracting(Role::getId).containsExactly(patient.getId());
    }
}
