package com.carechoice.backend.doctor;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Handles database operations for doctor availability.
 */
@Repository
public interface DoctorAvailabilityRepository
        extends JpaRepository<DoctorAvailability, UUID> {

    /**
     * Get all active weekly schedules for a doctor.
     *
     * Results are ordered by weekday and start time.
     */
    List<DoctorAvailability>
            findByDoctor_DoctorIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
                    UUID doctorId
            );

    /**
     * Get active working hours for a specific weekday.
     *
     * Monday = 1, Sunday = 7.
     */
    List<DoctorAvailability>
            findByDoctor_DoctorIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
                    UUID doctorId,
                    short dayOfWeek
            );
}