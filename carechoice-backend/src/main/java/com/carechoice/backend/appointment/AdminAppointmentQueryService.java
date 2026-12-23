package com.carechoice.backend.appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provides appointment information for administrators.
 */
@Service
public class AdminAppointmentQueryService {

    private static final String TIME_ZONE = "Europe/Istanbul";

    private final AppointmentRepository appointmentRepository;

    public AdminAppointmentQueryService(
            AppointmentRepository appointmentRepository) {

        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Retrieve all appointments.
     *
     * Newest appointment dates appear first.
     */
    @Transactional(readOnly = true)
    public List<AdminAppointmentResponse> getAllAppointments() {

        Sort sort = Sort.by(
                Sort.Order.desc("appointmentDate"),
                Sort.Order.desc("startTime")
        );

        return appointmentRepository.findAll(sort)
                .stream()
                .map(appointment -> new AdminAppointmentResponse(
                        appointment.getAppointmentId(),

                        appointment.getPatient().getId(),
                        appointment.getPatient().getEmail(),

                        appointment.getDoctor().getDoctorId(),
                        appointment.getDoctor().getFullName(),
                        appointment.getDoctor().getSpecialty(),

                        appointment.getAppointmentDate(),
                        appointment.getStartTime(),
                        appointment.getEndTime(),

                        appointment.getStatus(),
                        TIME_ZONE
                ))
                .toList();
    }

    /**
     * Appointment details displayed to administrators.
     */
    public record AdminAppointmentResponse(
            UUID appointmentId,
            UUID patientId,
            String patientEmail,
            UUID doctorId,
            String doctorName,
            String specialty,
            LocalDate appointmentDate,
            LocalTime startTime,
            LocalTime endTime,
            Appointment.Status status,
            String timeZone
    ) {
    }
}
