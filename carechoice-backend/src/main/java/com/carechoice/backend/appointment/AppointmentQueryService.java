package com.carechoice.backend.appointment;

import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.identity.AppUser;
import com.carechoice.backend.identity.AppUserRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Retrieves appointment records for patients.
 */
@Service
public class AppointmentQueryService {

    private static final String TIME_ZONE =
            "Europe/Istanbul";

    private final AppointmentRepository appointmentRepository;
    private final AppUserRepository userRepository;

    public AppointmentQueryService(
            AppointmentRepository appointmentRepository,
            AppUserRepository userRepository) {

        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Returns all appointments for an authenticated patient.
     *
     * The email must come from the authenticated
     * Spring Security session.
     */
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getMyAppointments(
            String patientEmail) {

        if (patientEmail == null || patientEmail.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        // Find the authenticated patient.
        AppUser patient = userRepository
                .findByEmailIgnoreCase(patientEmail)
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Patient session is no longer valid"
                ));

        // Retrieve only this patient's appointments.
        List<Appointment> appointments =
                appointmentRepository
                        .findByPatientOrderByAppointmentDateDescStartTimeDesc(
                                patient
                        );

        // Convert appointment entities into API responses.
        return appointments.stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Converts an appointment into a safe response.
     */
    private AppointmentResponse toResponse(
            Appointment appointment) {

        DoctorProfile doctor = appointment.getDoctor();

        return new AppointmentResponse(
                appointment.getAppointmentId(),
                doctor.getDoctorId(),
                doctor.getFullName(),
                doctor.getSpecialty(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getStatus(),
                TIME_ZONE
        );
    }

    /**
     * Appointment information returned to the patient.
     */
    public record AppointmentResponse(
            UUID appointmentId,
            UUID doctorId,
            String doctorName,
            String specialty,
            LocalDate appointmentDate,
            LocalTime startTime,
            LocalTime endTime,
            Appointment.Status status,
            String timeZone
    ) {
    }
}
