package com.carechoice.backend.doctor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST API for viewing available appointment slots.
 */
@RestController
@RequestMapping("/api/doctors")
public class AppointmentSlotController {

    private final AppointmentSlotService slotService;

    public AppointmentSlotController(
            AppointmentSlotService slotService) {

        this.slotService = slotService;
    }

    /**
     * Returns only appointment slots that are not booked.
     *
     * GET /api/doctors/{doctorId}/slots?date=YYYY-MM-DD
     */
    @GetMapping("/{doctorId}/slots")
    public List<AppointmentSlotService.AppointmentSlotResponse>
            getAvailableSlots(
                    @PathVariable UUID doctorId,
                    @RequestParam(required = false) String date) {

        if (date == null || date.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment date is required"
            );
        }

        LocalDate appointmentDate;

        try {
            appointmentDate = LocalDate.parse(date);

        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date must use YYYY-MM-DD format"
            );
        }

        /*
         * Retrieve available slots only.
         *
         * PENDING, CONFIRMED, and COMPLETED appointments
         * block their corresponding time slots.
         *
         * CANCELLED appointments do not block slots.
         */
        return slotService.getAvailableSlots(
                doctorId,
                appointmentDate
        );
    }
}
