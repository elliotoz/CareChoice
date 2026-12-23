package com.carechoice.backend.doctor;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Manages doctors' recurring weekly working hours.
 */
@Service
public class DoctorAvailabilityService {

    private final DoctorAvailabilityRepository availabilityRepository;
    private final DoctorProfileRepository doctorRepository;
    private final EntityManager entityManager;

    public DoctorAvailabilityService(
            DoctorAvailabilityRepository availabilityRepository,
            DoctorProfileRepository doctorRepository,
            EntityManager entityManager) {

        this.availabilityRepository = availabilityRepository;
        this.doctorRepository = doctorRepository;
        this.entityManager = entityManager;
    }

    /**
     * Returns all active working periods for a doctor.
     */
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getWeeklySchedule(
            UUID doctorId) {

        requireActiveDoctor(doctorId);

        return availabilityRepository
                .findByDoctor_DoctorIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
                        doctorId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns active working periods for one weekday.
     *
     * Monday = 1, Sunday = 7.
     */
    @Transactional(readOnly = true)
    public List<AvailabilityResponse> getDaySchedule(
            UUID doctorId,
            int dayOfWeek) {

        validateDay(dayOfWeek);
        requireActiveDoctor(doctorId);

        return availabilityRepository
                .findByDoctor_DoctorIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
                        doctorId,
                        (short) dayOfWeek
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Adds a recurring working period for a doctor.
     *
     * Rejects overlapping active periods.
     */
    @Transactional
    public AvailabilityResponse addAvailability(
            UUID doctorId,
            int dayOfWeek,
            LocalTime startTime,
            LocalTime endTime) {

        validateDay(dayOfWeek);
        validateWorkingHours(startTime, endTime);

        if (doctorId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor ID is required"
            );
        }

        /*
         * Lock the doctor's profile during schedule creation.
         *
         * This serializes concurrent availability changes
         * made through this service for the same doctor.
         */
        DoctorProfile doctor = entityManager.find(
                DoctorProfile.class,
                doctorId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (doctor == null || !doctor.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Active doctor not found"
            );
        }

        // Retrieve existing active periods for this day.
        List<DoctorAvailability> existingPeriods =
                availabilityRepository
                        .findByDoctor_DoctorIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
                                doctorId,
                                (short) dayOfWeek
                        );

        /*
         * Two periods overlap when:
         *
         * newStart < existingEnd
         * AND
         * existingStart < newEnd
         */
        for (DoctorAvailability existing : existingPeriods) {

            boolean overlaps =
                    startTime.isBefore(existing.getEndTime())
                    && existing.getStartTime().isBefore(endTime);

            if (overlaps) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Working hours overlap an existing schedule"
                );
            }
        }

        // Create the validated availability record.
        DoctorAvailability availability =
                new DoctorAvailability(
                        doctor,
                        dayOfWeek,
                        startTime,
                        endTime
                );

        // Save the new schedule to PostgreSQL.
        DoctorAvailability saved =
                availabilityRepository.saveAndFlush(availability);

        return toResponse(saved);
    }

    /**
     * Finds an active doctor before reading schedules.
     */
    private void requireActiveDoctor(UUID doctorId) {

        if (doctorId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor ID is required"
            );
        }

        doctorRepository
                .findByDoctorIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active doctor not found"
                ));
    }

    /**
     * Validates weekday values.
     */
    private void validateDay(int dayOfWeek) {

        if (dayOfWeek < 1 || dayOfWeek > 7) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Day of week must be between 1 and 7"
            );
        }
    }

    /**
     * Validates working hours.
     */
    private void validateWorkingHours(
            LocalTime startTime,
            LocalTime endTime) {

        if (startTime == null || endTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Start and end times are required"
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time"
            );
        }
    }

    /**
     * Converts an entity into a safe API response.
     */
    private AvailabilityResponse toResponse(
            DoctorAvailability availability) {

        return new AvailabilityResponse(
                availability.getAvailabilityId(),
                availability.getDoctor().getDoctorId(),
                availability.getDayOfWeek(),
                availability.getStartTime(),
                availability.getEndTime(),
                availability.isActive()
        );
    }

    /**
     * Data returned for a doctor's working period.
     */
    public record AvailabilityResponse(
            UUID availabilityId,
            UUID doctorId,
            int dayOfWeek,
            LocalTime startTime,
            LocalTime endTime,
            boolean active
    ) {
    }
}
