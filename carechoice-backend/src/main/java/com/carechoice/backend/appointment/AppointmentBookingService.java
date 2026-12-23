package com.carechoice.backend.appointment;

import com.carechoice.backend.doctor.AppointmentSlotService;
import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.doctor.DoctorProfileRepository;
import com.carechoice.backend.identity.AppUser;

import jakarta.persistence.EntityManager;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles patient appointment bookings.
 */
@Service
public class AppointmentBookingService {

    private static final ZoneId TIME_ZONE =
            ZoneId.of("Europe/Istanbul");

    private static final List<Appointment.Status>
            BLOCKING_STATUSES = List.of(
                    Appointment.Status.PENDING,
                    Appointment.Status.CONFIRMED,
                    Appointment.Status.COMPLETED
            );

    private final AppointmentRepository appointmentRepository;
    private final DoctorProfileRepository doctorRepository;
    private final AppointmentSlotService slotService;
    private final EntityManager entityManager;

    public AppointmentBookingService(
            AppointmentRepository appointmentRepository,
            DoctorProfileRepository doctorRepository,
            AppointmentSlotService slotService,
            EntityManager entityManager) {

        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.slotService = slotService;
        this.entityManager = entityManager;
    }

    /**
     * Books an appointment for an authenticated patient.
     *
     * The patientId must come from the authenticated session,
     * never from a patient-controlled request body.
     */
    @Transactional
    public BookingResponse bookAppointment(
            UUID patientId,
            UUID doctorId,
            LocalDate appointmentDate,
            LocalTime startTime) {

        // Validate required information.
        if (patientId == null ||
                doctorId == null ||
                appointmentDate == null ||
                startTime == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Patient, doctor, date and start time are required"
            );
        }

        // Find the patient.
        AppUser patient = entityManager.find(
                AppUser.class,
                patientId
        );

        if (patient == null || !patient.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Active patient not found"
            );
        }

        // Find the active doctor.
        DoctorProfile doctor = doctorRepository
                .findByDoctorIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active doctor not found"
                ));

        /*
         * Generate valid appointment slots.
         *
         * The slot service also checks for past dates.
         */
        List<AppointmentSlotService.AppointmentSlotResponse>
                possibleSlots = slotService.generateSlots(
                        doctorId,
                        appointmentDate
                );

        /*
         * Find the exact slot selected by the patient.
         *
         * Arbitrary appointment times are not allowed.
         */
        AppointmentSlotService.AppointmentSlotResponse
                selectedSlot = possibleSlots.stream()
                        .filter(slot ->
                                slot.startTime().equals(startTime)
                        )
                        .findFirst()
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Selected appointment time is not available"
                        ));

        LocalTime endTime = selectedSlot.endTime();

        // Check whether this slot overlaps an existing booking.
        boolean alreadyBooked = appointmentRepository
                .existsByDoctorAndAppointmentDateAndStatusInAndStartTimeLessThanAndEndTimeGreaterThan(
                        doctor,
                        appointmentDate,
                        BLOCKING_STATUSES,
                        endTime,
                        startTime
                );

        if (alreadyBooked) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This appointment time is already booked"
            );
        }

        // Create the appointment.
        Appointment appointment = new Appointment(
                patient,
                doctor,
                appointmentDate,
                startTime,
                endTime
        );

        try {
            /*
             * Save immediately so PostgreSQL checks the
             * double-booking exclusion constraint.
             */
            Appointment saved =
                    appointmentRepository.saveAndFlush(appointment);

            return new BookingResponse(
                    saved.getAppointmentId(),
                    patientId,
                    doctorId,
                    saved.getAppointmentDate(),
                    saved.getStartTime(),
                    saved.getEndTime(),
                    saved.getStatus(),
                    TIME_ZONE.getId()
            );

        } catch (DataIntegrityViolationException exception) {

            /*
             * PostgreSQL error 23P01 means an
             * exclusion constraint was violated.
             */
            if (isExclusionConflict(exception)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This appointment time is already booked"
                );
            }

            // Preserve other database errors.
            throw exception;
        }
    }

    /**
     * Checks whether PostgreSQL rejected an overlapping
     * appointment through its exclusion constraint.
     */
    private boolean isExclusionConflict(Throwable exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof SQLException sqlException) {
                if ("23P01".equals(sqlException.getSQLState())) {
                    return true;
                }
            }

            cause = cause.getCause();
        }

        return false;
    }

    /**
     * Data returned after an appointment is created.
     */
    public record BookingResponse(
            UUID appointmentId,
            UUID patientId,
            UUID doctorId,
            LocalDate appointmentDate,
            LocalTime startTime,
            LocalTime endTime,
            Appointment.Status status,
            String timeZone
    ) {
    }
}
