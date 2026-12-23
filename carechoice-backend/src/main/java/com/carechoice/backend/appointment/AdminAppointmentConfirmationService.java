package com.carechoice.backend.appointment;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Allows administrators to confirm patient appointments.
 */
@Service
public class AdminAppointmentConfirmationService {

    private static final ZoneId TIME_ZONE =
            ZoneId.of("Europe/Istanbul");

    private final AppointmentRepository appointmentRepository;

    public AdminAppointmentConfirmationService(
            AppointmentRepository appointmentRepository) {

        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Confirm a pending appointment.
     */
    @Transactional
    public ConfirmationResponse confirmAppointment(
            UUID appointmentId) {

        if (appointmentId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment ID is required"
            );
        }

        // Find the appointment in PostgreSQL.
        Appointment appointment = appointmentRepository
                .findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"
                ));

        // Read the appointment's current status.
        Appointment.Status status = appointment.getStatus();

        if (status == Appointment.Status.CONFIRMED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Appointment is already confirmed"
            );
        }

        if (status == Appointment.Status.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cancelled appointments cannot be confirmed"
            );
        }

        if (status == Appointment.Status.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Completed appointments cannot be confirmed"
            );
        }

        // Only pending appointments can be confirmed.
        if (status != Appointment.Status.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending appointments can be confirmed"
            );
        }

        // Determine appointment start time in Istanbul.
        ZonedDateTime appointmentStart =
                appointment.getAppointmentDate()
                        .atTime(appointment.getStartTime())
                        .atZone(TIME_ZONE);

        ZonedDateTime now = ZonedDateTime.now(TIME_ZONE);

        // Do not confirm appointments that have started.
        if (!appointmentStart.isAfter(now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot confirm an appointment that has already started"
            );
        }

        // Change appointment status to confirmed.
        appointment.setStatus(
                Appointment.Status.CONFIRMED
        );

        // Save the updated appointment.
        Appointment saved =
                appointmentRepository.saveAndFlush(appointment);

        return new ConfirmationResponse(
                saved.getAppointmentId(),
                saved.getStatus(),
                "Appointment confirmed successfully"
        );
    }

    /**
     * Response sent after successful confirmation.
     */
    public record ConfirmationResponse(
            UUID appointmentId,
            Appointment.Status status,
            String message
    ) {
    }
}
