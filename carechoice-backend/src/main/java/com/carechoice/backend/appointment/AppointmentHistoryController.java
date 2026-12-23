
package com.carechoice.backend.appointment;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

/**
 * REST API for retrieving patient appointment history.
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentHistoryController {

    private final AppointmentQueryService appointmentQueryService;

    public AppointmentHistoryController(
            AppointmentQueryService appointmentQueryService) {

        this.appointmentQueryService = appointmentQueryService;
    }

    /**
     * Retrieve appointments belonging to the
     * currently authenticated patient.
     *
     * GET /api/appointments/my
     */
    @GetMapping("/my")
    public List<AppointmentQueryService.AppointmentResponse>
            getMyAppointments(Authentication authentication) {

        // Verify authentication.
        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        // Only patients can access their appointment history.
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
                    "Only patients can view their appointments"
            );
        }

        // Get the email from the authenticated session.
        String patientEmail = authentication.getName();

        // Retrieve only this patient's appointments.
        return appointmentQueryService.getMyAppointments(
                patientEmail
        );
    }
}
