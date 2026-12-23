package com.carechoice.backend.appointment;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

/**
 * Administrator API for viewing appointments.
 */
@RestController
@RequestMapping("/api/admin/appointments")
public class AdminAppointmentController {

    private final AdminAppointmentQueryService appointmentQueryService;

    public AdminAppointmentController(
            AdminAppointmentQueryService appointmentQueryService) {

        this.appointmentQueryService = appointmentQueryService;
    }

    /**
     * Retrieve all patient appointments.
     *
     * GET /api/admin/appointments
     */
    @GetMapping
    public List<AdminAppointmentQueryService.AdminAppointmentResponse>
            getAllAppointments(Authentication authentication) {

        // Verify authentication.
        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        // Only administrators can view all appointments.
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

        return appointmentQueryService.getAllAppointments();
    }
}
