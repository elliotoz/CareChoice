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
 * Tests use a temporary PostgreSQL database.
 * The development database is not modified.
 *
 * Password requirement:
 * Minimum: 6 characters
 * Maximum: 64 characters
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PatientRegistrationIntegrationTest {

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
    static void configureDatabase(DynamicPropertyRegistry registry) {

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
     * Test normal patient registration.
     *
     * Verify:
     * - HTTP 201
     * - User saved
     * - Password hashed
     * - PATIENT role assigned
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

        // Plain-text passwords must never be stored.
        assertThat(savedUser.getPasswordHash())
                .isNotEqualTo(PASSWORD);

        // Verify the stored password hash.
        assertThat(passwordEncoder.matches(
                PASSWORD,
                savedUser.getPasswordHash()
        )).isTrue();

        // Confirm that the PATIENT role was saved.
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
     * Duplicate email registration must return HTTP 409.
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

        // Confirm there is only one account with this email.
        assertThat(userRepository.findAll().stream()
                .filter(user -> email.equals(user.getEmail()))
                .count()).isEqualTo(1);
    }

    /**
     * Reject invalid email addresses.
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
     * Six characters is the minimum accepted length.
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
     *
     * This reproduces the original registration bug.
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
     * Sixty-four characters is the maximum accepted length.
     *
     * Uses ASCII characters to remain within BCrypt's
     * 72-byte limit.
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
     * Malformed JSON must return a safe error.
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
     * Other API endpoints must remain protected.
     */
    @Test
    void blocksOtherApiEndpoints() throws Exception {

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isForbidden());
    }

    /**
     * Verify that registered passwords are hashed
     * and can be checked by the password encoder.
     */
    private void verifySavedPassword(
            String email,
            String rawPassword) {

        AppUser savedUser = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        assertThat(savedUser.getPasswordHash())
                .isNotEqualTo(rawPassword);

        assertThat(passwordEncoder.matches(
                rawPassword,
                savedUser.getPasswordHash()
        )).isTrue();
    }

    /**
     * Build test JSON for registration.
     *
     * All inputs are controlled by these tests.
     */
    private String registrationJson(
            String email,
            String password) {

        return """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, password);
    }
}
