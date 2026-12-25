package com.carechoice.backend.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.doctor.DoctorProfileRepository;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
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
class DoctorAuthenticationIntegrationTest {

    private static final String PASSWORD = "DoctorTest2026!";
    private static final String FULL_NAME = "Dr. Alice Nguyen";

    @SuppressWarnings("resource")
    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("carechoice_doctor_auth_test");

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

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DoctorProfileRepository doctorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void doctorCanLoginAndAccessDoctorSession() throws Exception {

        String email = registerDoctor();
        CsrfSession csrf = createCsrfSession();

        mockMvc.perform(post("/api/auth/doctor/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.fullName").value(FULL_NAME))
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.message").value("Login successful"));

        mockMvc.perform(get("/api/auth/doctor/me")
                .session(csrf.session()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.fullName").value(FULL_NAME))
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.authenticated").value(true));

        mockMvc.perform(get("/api/auth/me")
                .session(csrf.session()))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/appointments")
                .session(csrf.session()))
                .andExpect(status().isForbidden());
    }

    @Test
    void doctorLoginRejectsIncorrectPassword() throws Exception {

        String email = registerDoctor();
        CsrfSession csrf = createCsrfSession();

        mockMvc.perform(post("/api/auth/doctor/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, "WrongPassword2026!")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patientCannotLoginAsDoctorOrAccessDoctorSession()
            throws Exception {

        String email = "patient-" + UUID.randomUUID() + "@example.test";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "fullName": "Test Patient",
                          "email": "%s",
                          "password": "%s"
                        }
                        """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated());

        CsrfSession csrf = createCsrfSession();

        mockMvc.perform(post("/api/auth/doctor/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/doctor/me")
                .session(csrf.session()))
                .andExpect(status().isForbidden());
    }

    @Test
    void doctorLoginRequiresCsrfToken() throws Exception {

        String email = registerDoctor();

        mockMvc.perform(post("/api/auth/doctor/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void disabledDoctorCannotLogin() throws Exception {

        String email = registerDoctor();

        AppUser doctor = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow();

        doctor.setEnabled(false);
        userRepository.saveAndFlush(doctor);

        CsrfSession csrf = createCsrfSession();

        mockMvc.perform(post("/api/auth/doctor/login")
                .session(csrf.session())
                .header(csrf.headerName(), csrf.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    private String registerDoctor() {

        String email = "doctor-" + UUID.randomUUID() + "@example.test";

        Role doctorRole = roleRepository
                .findByName(Role.RoleName.DOCTOR)
                .orElseThrow();

        AppUser user = new AppUser(
                email,
                passwordEncoder.encode(PASSWORD)
        );

        user.addRole(doctorRole);
        userRepository.saveAndFlush(user);

        DoctorProfile profile = new DoctorProfile(
                user,
                FULL_NAME,
                "Cardiology",
                30
        );

        doctorRepository.saveAndFlush(profile);

        return email;
    }

    private CsrfSession createCsrfSession() throws Exception {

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

        return new CsrfSession(
                session,
                token.getHeaderName(),
                token.getToken()
        );
    }

    private String loginJson(String email, String password) {

        return """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, password);
    }

    private record CsrfSession(
            MockHttpSession session,
            String headerName,
            String token
    ) {
    }
}
