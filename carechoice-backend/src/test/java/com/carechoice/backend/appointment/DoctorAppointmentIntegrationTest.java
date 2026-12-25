package com.carechoice.backend.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.doctor.DoctorProfileRepository;
import com.carechoice.backend.identity.AppUser;
import com.carechoice.backend.identity.AppUserRepository;
import com.carechoice.backend.identity.Role;
import com.carechoice.backend.identity.RoleRepository;

import java.time.LocalDate;
import java.time.LocalTime;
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
class DoctorAppointmentIntegrationTest {

    private static final String PASSWORD = "DoctorTest2026!";

    @SuppressWarnings("resource")
    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:18")
                    .withDatabaseName("carechoice_doctor_appointments_test");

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
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void doctorCanOnlySeeOwnAppointments() throws Exception {

        DoctorProfile doctorA = createDoctor("Dr. Alice Nguyen");
        DoctorProfile doctorB = createDoctor("Dr. James Wilson");

        AppUser john = createPatient("John Smith");
        AppUser mary = createPatient("Mary Johnson");

        LocalDate appointmentDate = LocalDate.of(2027, 1, 15);

        appointmentRepository.saveAndFlush(
                new Appointment(
                        john,
                        doctorA,
                        appointmentDate,
                        LocalTime.of(9, 0),
                        LocalTime.of(9, 30)
                )
        );

        appointmentRepository.saveAndFlush(
                new Appointment(
                        mary,
                        doctorB,
                        appointmentDate,
                        LocalTime.of(10, 0),
                        LocalTime.of(10, 30)
                )
        );

        MockHttpSession session = login(
                doctorA.getUser().getEmail(),
                "/api/auth/doctor/login"
        );

        mockMvc.perform(get("/api/doctor/appointments/my")
                .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].patientName").value("John Smith"))
                .andExpect(jsonPath("$[0].patientEmail")
                        .value(john.getEmail()))
                .andExpect(jsonPath("$[0].doctorId")
                        .value(doctorA.getDoctorId().toString()))
                .andExpect(jsonPath("$[0].appointmentDate")
                        .value("2027-01-15"))
                .andExpect(jsonPath("$[0].startTime").value("09:00:00"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void doctorWithNoAppointmentsReceivesEmptyList() throws Exception {

        DoctorProfile doctor = createDoctor("Dr. Sarah Chen");

        MockHttpSession session = login(
                doctor.getUser().getEmail(),
                "/api/auth/doctor/login"
        );

        mockMvc.perform(get("/api/doctor/appointments/my")
                .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void patientCannotAccessDoctorAppointments() throws Exception {

        AppUser patient = createPatient("Test Patient");

        MockHttpSession session = login(
                patient.getEmail(),
                "/api/auth/login"
        );

        mockMvc.perform(get("/api/doctor/appointments/my")
                .session(session))
                .andExpect(status().isForbidden());
    }

    private DoctorProfile createDoctor(String name) {

        AppUser user = createUser(
                Role.RoleName.DOCTOR,
                null
        );

        DoctorProfile profile = new DoctorProfile(
                user,
                name,
                "Cardiology",
                30
        );

        return doctorRepository.saveAndFlush(profile);
    }

    private AppUser createPatient(String name) {

        return createUser(Role.RoleName.PATIENT, name);
    }

    private AppUser createUser(Role.RoleName roleName, String name) {

        String email = "test-" + UUID.randomUUID() + "@example.test";

        Role role = roleRepository
                .findByName(roleName)
                .orElseThrow();

        AppUser user = new AppUser(
                email,
                passwordEncoder.encode(PASSWORD)
        );

        user.setFullName(name);
        user.addRole(role);

        return userRepository.saveAndFlush(user);
    }

    private MockHttpSession login(
            String email,
            String endpoint) throws Exception {

        MvcResult csrfResult = mockMvc
                .perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session =
                (MockHttpSession) csrfResult.getRequest()
                        .getSession(false);

        CsrfToken csrfToken =
                (CsrfToken) csrfResult.getRequest()
                        .getAttribute(CsrfToken.class.getName());

        assertThat(session).isNotNull();
        assertThat(csrfToken).isNotNull();

        mockMvc.perform(post(endpoint)
                .session(session)
                .header(
                        csrfToken.getHeaderName(),
                        csrfToken.getToken()
                )
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "email": "%s",
                          "password": "%s"
                        }
                        """.formatted(email, PASSWORD)))
                .andExpect(status().isOk());

        return session;
    }
}
