package com.carechoice.backend.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PatientProfileIntegrationTest {

    private static final String PASSWORD = "CareChoiceTest2026!";

    @SuppressWarnings("resource")
    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("carechoice_profile_test");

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
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository userRepository;

    @Test
    void patientCanUpdateMissingFullName() throws Exception {
        String email = registerPatient();

        AppUser patient = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        patient.setFullName(null);
        userRepository.saveAndFlush(patient);

        CsrfSession csrf = loginPatient(email);

        mockMvc.perform(patch("/api/auth/profile")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fullName":"  John Smith  "}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.fullName").value("John Smith"));

        mockMvc.perform(get("/api/auth/me")
                .session(csrf.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("John Smith"));

        AppUser updated = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        assertThat(updated.getFullName()).isEqualTo("John Smith");
    }

    @Test
    void rejectsBlankAndLongNames() throws Exception {
        String email = registerPatient();
        CsrfSession csrf = loginPatient(email);

        mockMvc.perform(patch("/api/auth/profile")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fullName":"   "}
                        """))
                .andExpect(status().isBadRequest());

        String longName = "A".repeat(121);

        mockMvc.perform(patch("/api/auth/profile")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fullName":"%s"}
                        """.formatted(longName)))
                .andExpect(status().isBadRequest());

        AppUser patient = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        assertThat(patient.getFullName()).isEqualTo("Original Patient");
    }

    @Test
    void profileUpdateRequiresCsrfToken() throws Exception {
        String email = registerPatient();
        CsrfSession csrf = loginPatient(email);

        mockMvc.perform(patch("/api/auth/profile")
                .session(csrf.session())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fullName":"John Smith"}
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void updatingProfileDoesNotChangeAnotherPatient() throws Exception {
        String firstEmail = registerPatient();
        String secondEmail = registerPatient();

        CsrfSession csrf = loginPatient(firstEmail);

        mockMvc.perform(patch("/api/auth/profile")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fullName":"Updated Patient"}
                        """))
                .andExpect(status().isOk());

        AppUser first = userRepository
                .findByEmailIgnoreCase(firstEmail)
                .orElseThrow();

        AppUser second = userRepository
                .findByEmailIgnoreCase(secondEmail)
                .orElseThrow();

        assertThat(first.getFullName()).isEqualTo("Updated Patient");
        assertThat(second.getFullName()).isEqualTo("Original Patient");
    }

    private String registerPatient() throws Exception {
        String email = "profile-" + UUID.randomUUID() + "@example.test";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "fullName":"Original Patient",
                          "email":"%s",
                          "password":"%s"
                        }
                        """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated());

        return email;
    }

    private CsrfSession loginPatient(String email) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) result.getRequest().getSession(false);

        CsrfToken token =
                (CsrfToken) result.getRequest()
                        .getAttribute(CsrfToken.class.getName());

        assertThat(session).isNotNull();
        assertThat(token).isNotNull();

        mockMvc.perform(post("/api/auth/login")
                .session(session)
                .header(token.getHeaderName(), token.getToken())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "email":"%s",
                          "password":"%s"
                        }
                        """.formatted(email, PASSWORD)))
                .andExpect(status().isOk());

        return new CsrfSession(
                session,
                token.getHeaderName(),
                token.getToken()
        );
    }

    private record CsrfSession(
            MockHttpSession session,
            String headerName,
            String token
    ) {
    }
}
