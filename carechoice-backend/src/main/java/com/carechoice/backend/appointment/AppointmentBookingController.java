package com.carechoice.backend.appointment;

import com.carechoice.backend.identity.AppUser;
import com.carechoice.backend.identity.AppUserRepository;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

/**
 * REST API for patient appointment bookings.
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentBookingController {

    private final AppointmentBookingService bookingService;
    private final AppUserRepository userRepository;

    public AppointmentBookingController(
            AppointmentBookingService bookingService,
            AppUserRepository userRepository) {

        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    /**
     * Create an appointment for an authenticated patient.
     *
     * POST /api/appointments
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentBookingService.BookingResponse
            bookAppointment(
                    @Valid @RequestBody
                    CreateAppointmentRequest request,
                    Authentication authentication) {

        /*
         * Check that the user is authenticated.
         */
        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        /*
         * Only patients can create appointments.
         */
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
                    "Only patients can book appointments"
            );
        }

        /*
         * The authenticated principal contains the
         * patient's email address.
         */
        String patientEmail = authentication.getName();

        /*
         * Retrieve the patient from PostgreSQL.
         *
         * Never accept a patient ID from the request body.
         */
        AppUser patient = userRepository
                .findByEmailIgnoreCase(patientEmail)
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Patient session is no longer valid"
                ));

        /*
         * Create the appointment using the verified
         * patient ID.
         */
        return bookingService.bookAppointment(
                patient.getId(),
                request.doctorId(),
                request.appointmentDate(),
                request.startTime()
        );
    }

    /**
     * Request body for creating an appointment.
     */
    public record CreateAppointmentRequest(

            @NotNull(message = "Doctor ID is required")
            UUID doctorId,

            @NotNull(message = "Appointment date is required")
            LocalDate appointmentDate,

            @NotNull(message = "Start time is required")
            LocalTime startTime

    ) {
    }
}
