package com.carechoice.backend.appointment;

import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.identity.AppUser;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Handles database operations for patient appointments.
 */
@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, UUID> {

    /**
     * Get all appointments belonging to a patient.
     *
     * Newest appointment dates appear first.
     */
    List<Appointment>
            findByPatientOrderByAppointmentDateDescStartTimeDesc(
                    AppUser patient
            );

    /**
     * Get all appointments for a doctor on a specific date.
     *
     * Results are ordered by start time.
     */
    List<Appointment>
            findByDoctorAndAppointmentDateOrderByStartTimeAsc(
                    DoctorProfile doctor,
                    LocalDate appointmentDate
            );

    /**
     * Get a doctor's appointments with selected statuses.
     *
     * Example statuses:
     * PENDING, CONFIRMED, COMPLETED.
     */
    List<Appointment>
            findByDoctorAndAppointmentDateAndStatusInOrderByStartTimeAsc(
                    DoctorProfile doctor,
                    LocalDate appointmentDate,
                    Collection<Appointment.Status> statuses
            );

    /**
     * Check whether an appointment overlaps an existing
     * appointment with one of the selected statuses.
     *
     * Overlap rule:
     * existingStart < newEnd
     * AND
     * existingEnd > newStart
     */
    boolean
            existsByDoctorAndAppointmentDateAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                    DoctorProfile doctor,
                    LocalDate appointmentDate,
                    Collection<Appointment.Status> statuses,
                    LocalTime newEnd,
                    LocalTime newStart
            );
}
