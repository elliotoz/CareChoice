package com.carechoice.backend.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Integration tests for CareChoice patient registration.
 *
 * Uses a temporary PostgreSQL database.
 * The development database remains unchanged.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PatientRegistrationIntegrationTest {

    private static final String FULL_NAME = "Test Patient";

    private static final String PASSWORD =
            "CareChoiceTest_2026!";

    private static final String PASSWORD_ERROR =
            "Password must be between 6 and 64 characters";

    @SuppressWarnings("resource")
    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("carechoice_registration_test");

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

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * Verify successful registration, stored full name,
     * password hashing, and PATIENT role assignment.
     */
    @Test
    void registersPatientSuccessfully() throws Exception {

        String email = "registration-success@example.test";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.emailVerified").value(false))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        AppUser savedUser = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        assertThat(savedUser.getFullName())
                .isEqualTo(FULL_NAME);

        assertThat(savedUser.getPasswordHash())
                .isNotEqualTo(PASSWORD);

        assertThat(passwordEncoder.matches(
                PASSWORD,
                savedUser.getPasswordHash()
        )).isTrue();

        Integer patientRoleCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM user_roles ur
                JOIN roles r ON r.id = ur.role_id
                WHERE ur.user_id = ?
                  AND r.name = 'PATIENT'
                """,
                Integer.class,
                savedUser.getId()
        );

        assertThat(patientRoleCount).isEqualTo(1);
    }

    /**
     * Missing full name must return HTTP 400.
     */
    @Test
    void rejectsMissingFullName() throws Exception {

        String body = """
                {
                  "email": "missing-name@example.test",
                  "password": "CareChoiceTest_2026!"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Full name is required"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * Blank names must also be rejected.
     */
    @Test
    void rejectsBlankFullName() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(
                        "   ",
                        "blank-name@example.test",
                        PASSWORD
                )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Full name is required"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * Names longer than 120 characters must be rejected.
     */
    @Test
    void rejectsFullNameOver120Characters() throws Exception {

        String longName = "A".repeat(121);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(
                        longName,
                        "long-name@example.test",
                        PASSWORD
                )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Full name must not exceed 120 characters"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * Leading and trailing spaces are removed.
     */
    @Test
    void trimsFullNameBeforeSaving() throws Exception {

        String email = "trimmed-name@example.test";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(
                        "  Jordan Smith  ",
                        email,
                        PASSWORD
                )))
                .andExpect(status().isCreated());

        AppUser savedUser = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        assertThat(savedUser.getFullName())
                .isEqualTo("Jordan Smith");
    }

    /**
     * Duplicate emails must return HTTP 409.
     */
    @Test
    void rejectsDuplicateEmail() throws Exception {

        String email = "registration-duplicate@example.test";
        String body = registrationJson(email, PASSWORD);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("This email is already registered. "
                                + "Use another email or sign in."))
                .andExpect(jsonPath("$.trace").doesNotExist());

        assertThat(userRepository.findAll().stream()
                .filter(user -> email.equals(user.getEmail()))
                .count()).isEqualTo(1);
    }

    /**
     * Invalid email addresses must be rejected.
     */
    @Test
    void rejectsInvalidEmail() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(
                        "invalid-email",
                        PASSWORD
                )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Enter a valid email address"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * Five-character passwords must be rejected.
     */
    @Test
    void rejectsFiveCharacterPassword() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(
                        "password-five@example.test",
                        "12345"
                )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value(PASSWORD_ERROR))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * Six characters is the minimum accepted password.
     */
    @Test
    void acceptsSixCharacterPassword() throws Exception {

        String email = "password-six@example.test";
        String password = "abc123";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(email, password)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        verifySavedPassword(email, password);
    }

    /**
     * Ten-character passwords must be accepted.
     */
    @Test
    void acceptsTenCharacterPassword() throws Exception {

        String email = "password-ten@example.test";
        String password = "Abcdef1234";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(email, password)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        verifySavedPassword(email, password);
    }

    /**
     * Sixty-four ASCII characters must be accepted.
     */
    @Test
    void acceptsSixtyFourCharacterPassword() throws Exception {

        String email = "password-sixtyfour@example.test";
        String password = "A".repeat(64);

        assertThat(password).hasSize(64);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(email, password)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        verifySavedPassword(email, password);
    }

    /**
     * Sixty-five characters must be rejected.
     */
    @Test
    void rejectsSixtyFiveCharacterPassword() throws Exception {

        String password = "A".repeat(65);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson(
                        "password-sixtyfive@example.test",
                        password
                )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value(PASSWORD_ERROR))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * Invalid JSON must return a safe error.
     */
    @Test
    void rejectsMalformedJson() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Please provide a valid JSON request."))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * Other protected endpoints must remain inaccessible
     * without authentication.
     */
    @Test
    void blocksOtherApiEndpoints() throws Exception {

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isForbidden());
    }

    /**
     * Verify that a user's password is stored as a hash.
     */
    private void verifySavedPassword(
            String email,
            String rawPassword) {

        AppUser savedUser = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        assertThat(savedUser.getFullName())
                .isEqualTo(FULL_NAME);

        assertThat(savedUser.getPasswordHash())
                .isNotEqualTo(rawPassword);

        assertThat(passwordEncoder.matches(
                rawPassword,
                savedUser.getPasswordHash()
        )).isTrue();
    }

    /**
     * Create registration JSON with the default test name.
     */
    private String registrationJson(
            String email,
            String password) {

        return registrationJson(
                FULL_NAME,
                email,
                password
        );
    }

    /**
     * Create registration JSON with a custom full name.
     */
    private String registrationJson(
            String fullName,
            String email,
            String password) {

        return """
                {
                  "fullName": "%s",
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(fullName, email, password);
    }
}
