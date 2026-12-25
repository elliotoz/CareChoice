package com.carechoice.backend.appointment;

import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.identity.AppUser;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppointmentRepository
        extends JpaRepository<Appointment, UUID> {

    List<Appointment>
            findByPatientOrderByAppointmentDateDescStartTimeDesc(
                    AppUser patient
            );

    List<Appointment>
            findByDoctorAndAppointmentDateOrderByStartTimeAsc(
                    DoctorProfile doctor,
                    LocalDate appointmentDate
            );

    List<Appointment>
            findByDoctorAndAppointmentDateAndStatusInOrderByStartTimeAsc(
                    DoctorProfile doctor,
                    LocalDate appointmentDate,
                    Collection<Appointment.Status> statuses
            );

    boolean
            existsByDoctorAndAppointmentDateAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                    DoctorProfile doctor,
                    LocalDate appointmentDate,
                    Collection<Appointment.Status> statuses,
                    LocalTime newEnd,
                    LocalTime newStart
            );

    @EntityGraph(attributePaths = {"patient", "doctor"})
    List<Appointment>
            findByDoctor_DoctorIdOrderByAppointmentDateAscStartTimeAsc(
                    UUID doctorId
            );
}
