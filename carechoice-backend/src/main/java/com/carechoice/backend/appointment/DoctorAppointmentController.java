package com.carechoice.backend.appointment;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/doctor/appointments")
public class DoctorAppointmentController {

    private final DoctorAppointmentQueryService appointmentQueryService;

    public DoctorAppointmentController(
            DoctorAppointmentQueryService appointmentQueryService) {

        this.appointmentQueryService = appointmentQueryService;
    }

    @GetMapping("/my")
    public List<DoctorAppointmentQueryService.DoctorAppointmentResponse>
            getMyAppointments(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Doctor authentication required"
            );
        }

        boolean isDoctor = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_DOCTOR".equals(authority.getAuthority())
                );

        if (!isDoctor) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Doctor access required"
            );
        }

        return appointmentQueryService.getMyAppointments(
                authentication.getName()
        );
    }
}
