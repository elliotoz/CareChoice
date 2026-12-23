package com.carechoice.backend.appointment;

import com.carechoice.backend.identity.AppUser;
import com.carechoice.backend.identity.AppUserRepository;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles appointment cancellation for patients.
 */
@Service
public class AppointmentCancellationService {

    private static final ZoneId TIME_ZONE =
            ZoneId.of("Europe/Istanbul");

    private final AppointmentRepository appointmentRepository;
    private final AppUserRepository userRepository;

    public AppointmentCancellationService(
            AppointmentRepository appointmentRepository,
            AppUserRepository userRepository) {

        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    /**
     * Cancel an appointment belonging to
     * the authenticated patient.
     */
    @Transactional
    public CancellationResponse cancelAppointment(
            String patientEmail,
            UUID appointmentId) {

        // Verify the authenticated patient's email.
        if (patientEmail == null || patientEmail.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        if (appointmentId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment ID is required"
            );
        }

        // Retrieve the authenticated patient.
        AppUser patient = userRepository
                .findByEmailIgnoreCase(patientEmail)
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Patient session is no longer valid"
                ));

        /*
         * Retrieve the appointment.
         *
         * Return 404 when it does not exist
         * or belongs to another patient.
         */
        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .filter(record ->
                        record.getPatient()
                                .getId()
                                .equals(patient.getId())
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        // Check the current appointment status.
        Appointment.Status status = appointment.getStatus();

        if (status == Appointment.Status.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment is already cancelled"
            );
        }

        if (status == Appointment.Status.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Completed appointments cannot be cancelled"
            );
        }

        /*
         * Only PENDING or CONFIRMED appointments
         * can be cancelled.
         */
        if (status != Appointment.Status.PENDING
                && status != Appointment.Status.CONFIRMED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment cannot be cancelled"
            );
        }

        // Calculate appointment start in Istanbul time.
        ZonedDateTime appointmentStart =
                appointment.getAppointmentDate()
                        .atTime(appointment.getStartTime())
                        .atZone(TIME_ZONE);

        ZonedDateTime now = ZonedDateTime.now(TIME_ZONE);

        // Prevent cancelling appointments that have started.
        if (!appointmentStart.isAfter(now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment has already started"
            );
        }

        // Update the appointment status.
        appointment.setStatus(
                Appointment.Status.CANCELLED
        );

        // Save the change to PostgreSQL.
        Appointment saved =
                appointmentRepository.saveAndFlush(appointment);

        return new CancellationResponse(
                saved.getAppointmentId(),
                saved.getStatus(),
                "Appointment cancelled successfully"
        );
    }

    /**
     * Response returned after cancellation.
     */
    public record CancellationResponse(
            UUID appointmentId,
            Appointment.Status status,
            String message
    ) {
    }
}
