package com.carechoice.backend.appointment;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

/**
 * REST API for cancelling patient appointments.
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentCancellationController {

    private final AppointmentCancellationService cancellationService;

    public AppointmentCancellationController(
            AppointmentCancellationService cancellationService) {

        this.cancellationService = cancellationService;
    }

    /**
     * Cancel an appointment belonging to
     * the currently authenticated patient.
     *
     * POST /api/appointments/{appointmentId}/cancel
     */
    @PostMapping("/{appointmentId}/cancel")
    public AppointmentCancellationService.CancellationResponse
            cancelAppointment(
                    @PathVariable UUID appointmentId,
                    Authentication authentication) {

        // Verify that the user is authenticated.
        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        // Only patients can cancel appointments.
        boolean isPatient = authentication
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_PATIENT".equals(
                                authority.getAuthority()
                        )
                );

        if (!isPatient) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only patients can cancel appointments"
            );
        }

        /*
         * Get the authenticated patient's email.
         *
         * Never accept the patient's identity
         * from the request body.
         */
        String patientEmail = authentication.getName();

        /*
         * The service checks:
         *
         * 1. Appointment ownership.
         * 2. Appointment status.
         * 3. Appointment start time.
         *
         * If valid, it changes the status to CANCELLED.
         */
        return cancellationService.cancelAppointment(
                patientEmail,
                appointmentId
        );
    }
}
