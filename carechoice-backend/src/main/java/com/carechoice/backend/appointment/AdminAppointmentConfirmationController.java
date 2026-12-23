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
 * REST API for administrator appointment confirmation.
 */
@RestController
@RequestMapping("/api/admin/appointments")
public class AdminAppointmentConfirmationController {

    private final AdminAppointmentConfirmationService confirmationService;

    public AdminAppointmentConfirmationController(
            AdminAppointmentConfirmationService confirmationService) {

        this.confirmationService = confirmationService;
    }

    /**
     * Confirm a pending appointment.
     *
     * POST /api/admin/appointments/{appointmentId}/confirm
     */
    @PostMapping("/{appointmentId}/confirm")
    public AdminAppointmentConfirmationService.ConfirmationResponse
            confirmAppointment(
                    @PathVariable UUID appointmentId,
                    Authentication authentication) {

        // Verify authentication.
        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        // Only administrators can confirm appointments.
        boolean isAdmin = authentication
                .getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(
                                authority.getAuthority()
                        )
                );

        if (!isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator access required"
            );
        }

        // Validate and confirm the appointment.
        return confirmationService.confirmAppointment(
                appointmentId
        );
    }
}
