package com.carechoice.backend.doctor;

import com.carechoice.backend.appointment.Appointment;
import com.carechoice.backend.appointment.AppointmentRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Generates appointment slots for doctors.
 *
 * All dates and times use Europe/Istanbul.
 */
@Service
public class AppointmentSlotService {

    private static final ZoneId TIME_ZONE =
            ZoneId.of("Europe/Istanbul");

    /**
     * These appointment statuses block a time slot.
     *
     * CANCELLED appointments do not block slots.
     */
    private static final List<Appointment.Status>
            BLOCKING_STATUSES = List.of(
                    Appointment.Status.PENDING,
                    Appointment.Status.CONFIRMED,
                    Appointment.Status.COMPLETED
            );

    private final DoctorProfileRepository doctorRepository;

    private final DoctorAvailabilityRepository availabilityRepository;

    private final AppointmentRepository appointmentRepository;

    public AppointmentSlotService(
            DoctorProfileRepository doctorRepository,
            DoctorAvailabilityRepository availabilityRepository,
            AppointmentRepository appointmentRepository) {

        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
        this.appointmentRepository = appointmentRepository;
    }

    /**
     * Generates possible appointment slots.
     *
     * Used internally by the booking service to verify
     * that a requested time fits the doctor's schedule.
     *
     * This method does not remove booked slots.
     */
    @Transactional(readOnly = true)
    public List<AppointmentSlotResponse> generateSlots(
            UUID doctorId,
            LocalDate date) {

        if (doctorId == null || date == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor ID and appointment date are required"
            );
        }

        ZonedDateTime now = ZonedDateTime.now(TIME_ZONE);

        LocalDate today = now.toLocalDate();
        LocalTime currentTime = now.toLocalTime();

        // Reject appointments in the past.
        if (date.isBefore(today)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment date cannot be in the past"
            );
        }

        // Find the active doctor.
        DoctorProfile doctor = doctorRepository
                .findByDoctorIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active doctor not found"
                ));

        int consultationMinutes =
                doctor.getConsultationMinutes();

        if (consultationMinutes <= 0) {
            throw new IllegalStateException(
                    "Doctor consultation duration is invalid"
            );
        }

        // Monday = 1, Sunday = 7.
        short dayOfWeek =
                (short) date.getDayOfWeek().getValue();

        List<DoctorAvailability> workingPeriods =
                availabilityRepository
                        .findByDoctor_DoctorIdAndDayOfWeekAndActiveTrueOrderByStartTimeAsc(
                                doctorId,
                                dayOfWeek
                        );

        List<AppointmentSlotResponse> slots =
                new ArrayList<>();

        // Generate slots inside each working period.
        for (DoctorAvailability period : workingPeriods) {

            LocalTime slotStart = period.getStartTime();
            LocalTime workingEnd = period.getEndTime();

            while (Duration.between(
                    slotStart,
                    workingEnd
            ).toMinutes() >= consultationMinutes) {

                LocalTime slotEnd =
                        slotStart.plusMinutes(consultationMinutes);

                // Exclude past times when the date is today.
                boolean isFutureSlot =
                        date.isAfter(today)
                        || slotStart.isAfter(currentTime);

                if (isFutureSlot) {
                    slots.add(new AppointmentSlotResponse(
                            doctorId,
                            date,
                            slotStart,
                            slotEnd,
                            TIME_ZONE.getId()
                    ));
                }

                slotStart = slotEnd;
            }
        }

        return List.copyOf(slots);
    }

    /**
     * NEW: Returns only unbooked appointment slots.
     *
     * Used by the patient-facing appointment API.
     */
    @Transactional(readOnly = true)
    public List<AppointmentSlotResponse> getAvailableSlots(
            UUID doctorId,
            LocalDate date) {

        // First, generate possible working-hour slots.
        List<AppointmentSlotResponse> possibleSlots =
                generateSlots(doctorId, date);

        if (possibleSlots.isEmpty()) {
            return List.of();
        }

        // Retrieve the doctor.
        DoctorProfile doctor = doctorRepository
                .findByDoctorIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active doctor not found"
                ));

        /*
         * Retrieve appointments that block time slots.
         *
         * CANCELLED appointments are excluded.
         */
        List<Appointment> bookedAppointments =
                appointmentRepository
                        .findByDoctorAndAppointmentDateAndStatusInOrderByStartTimeAsc(
                                doctor,
                                date,
                                BLOCKING_STATUSES
                        );

        /*
         * Keep only slots that do not overlap
         * an existing appointment.
         */
        return possibleSlots.stream()
                .filter(slot -> bookedAppointments.stream()
                        .noneMatch(appointment ->

                                slot.startTime().isBefore(
                                        appointment.getEndTime()
                                )

                                &&

                                appointment.getStartTime().isBefore(
                                        slot.endTime()
                                )
                        )
                )
                .toList();
    }

    /**
     * Represents an appointment slot.
     */
    public record AppointmentSlotResponse(
            UUID doctorId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String timeZone
    ) {
    }
}
