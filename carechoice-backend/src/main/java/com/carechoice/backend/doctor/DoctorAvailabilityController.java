package com.carechoice.backend.doctor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API for managing doctors' weekly availability.
 */
@RestController
@RequestMapping("/api")
public class DoctorAvailabilityController {

    private final DoctorAvailabilityService availabilityService;

    public DoctorAvailabilityController(
            DoctorAvailabilityService availabilityService) {

        this.availabilityService = availabilityService;
    }

    /**
     * Patients can view a doctor's weekly schedule.
     *
     * GET /api/doctors/{doctorId}/availability
     *
     * Optional filter:
     * GET /api/doctors/{doctorId}/availability?dayOfWeek=1
     */
    @GetMapping("/doctors/{doctorId}/availability")
    public List<DoctorAvailabilityService.AvailabilityResponse>
            getAvailability(
                    @PathVariable UUID doctorId,
                    @RequestParam(required = false)
                    Integer dayOfWeek) {

        // Return the entire weekly schedule.
        if (dayOfWeek == null) {
            return availabilityService
                    .getWeeklySchedule(doctorId);
        }

        // Return availability for one weekday.
        return availabilityService
                .getDaySchedule(doctorId, dayOfWeek);
    }

    /**
     * Administrators can add a working period.
     *
     * POST /api/admin/doctors/{doctorId}/availability
     */
    @PostMapping("/admin/doctors/{doctorId}/availability")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorAvailabilityService.AvailabilityResponse
            addAvailability(
                    @PathVariable UUID doctorId,
                    @Valid @RequestBody
                    CreateAvailabilityRequest request) {

        return availabilityService.addAvailability(
                doctorId,
                request.dayOfWeek(),
                request.startTime(),
                request.endTime()
        );
    }

    /**
     * Input required when creating working hours.
     */
    public record CreateAvailabilityRequest(

            @NotNull(message = "Day of week is required")
            @Min(value = 1, message = "Minimum weekday is 1")
            @Max(value = 7, message = "Maximum weekday is 7")
            Integer dayOfWeek,

            @NotNull(message = "Start time is required")
            LocalTime startTime,

            @NotNull(message = "End time is required")
            LocalTime endTime

    ) {
    }
}
