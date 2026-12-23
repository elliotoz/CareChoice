package com.carechoice.backend.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Tests patient login, session persistence,
 * CSRF protection, and logout.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PatientAuthenticationIntegrationTest {

    private static final String PASSWORD =
            "CareChoiceTest_2026!";

    @SuppressWarnings("resource")
    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("carechoice_authentication_test");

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

    /**
     * Valid credentials create a session that
     * remains authenticated on another request.
     */
    @Test
    void loginCreatesPersistentSession() throws Exception {

        String email = uniqueEmail();
        registerPatient(email);

        CsrfSession csrf = createCsrfSession();

        mockMvc.perform(post("/api/auth/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andExpect(jsonPath("$.message")
                        .value("Login successful"));

        mockMvc.perform(get("/api/auth/me")
                .session(csrf.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.authenticated").value(true));
    }

    /**
     * An incorrect password must return 401.
     */
    @Test
    void rejectsIncorrectPassword() throws Exception {

        String email = uniqueEmail();
        registerPatient(email);

        CsrfSession csrf = createCsrfSession();

        mockMvc.perform(post("/api/auth/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, "IncorrectPassword123!")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Email or password is incorrect"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /**
     * An unknown email must produce the same
     * error as an incorrect password.
     */
    @Test
    void rejectsUnknownEmail() throws Exception {

        CsrfSession csrf = createCsrfSession();

        mockMvc.perform(post("/api/auth/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(uniqueEmail(), PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("Email or password is incorrect"));
    }

    /**
     * Login without a CSRF token is forbidden.
     */
    @Test
    void rejectsLoginWithoutCsrfToken() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(uniqueEmail(), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    /**
     * Logout must invalidate the authenticated session.
     */
    @Test
    void logoutInvalidatesSession() throws Exception {

        String email = uniqueEmail();
        registerPatient(email);

        CsrfSession csrf = createCsrfSession();

        // Log in.
        mockMvc.perform(post("/api/auth/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isOk());

        // Confirm session access.
        mockMvc.perform(get("/api/auth/me")
                .session(csrf.session()))
                .andExpect(status().isOk());

        // Log out.
        mockMvc.perform(post("/api/auth/logout")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Logout successful"));

        // The old session must be invalid.
        assertThat(csrf.session().isInvalid()).isTrue();
    }

    /**
     * Creates a patient through the existing
     * registration API.
     */
    private void registerPatient(String email) throws Exception {

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isCreated());
    }

    /**
     * Obtains a CSRF token and its HTTP session.
     */
    private CsrfSession createCsrfSession() throws Exception {

        MvcResult result = mockMvc.perform(
                get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result.getRequest()
                        .getSession(false);

        CsrfToken token =
                (CsrfToken) result.getRequest()
                        .getAttribute(CsrfToken.class.getName());

        assertThat(session).isNotNull();
        assertThat(token).isNotNull();

        return new CsrfSession(
                session,
                token.getHeaderName(),
                token.getToken()
        );
    }

    /**
     * Generates a different test email each time.
     */
    private String uniqueEmail() {
        return "auth-" + UUID.randomUUID() + "@example.test";
    }

    /**
     * Builds a JSON request using controlled test values.
     */
    private String loginJson(String email, String password) {

        return """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, password);
    }

    /**
     * Keeps the CSRF token associated with its session.
     */
    private record CsrfSession(
            MockHttpSession session,
            String headerName,
            String token
    ) {
    }
}
