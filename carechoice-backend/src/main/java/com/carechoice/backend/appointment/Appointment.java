package com.carechoice.backend.appointment;

import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.identity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Represents an appointment between a patient and a doctor.
 *
 * Appointment dates and times use Europe/Istanbul.
 */
@Entity
@Table(name = "appointments")
public class Appointment {

    /**
     * Supported appointment statuses.
     */
    public enum Status {
        PENDING,
        CONFIRMED,
        CANCELLED,
        COMPLETED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "appointment_id", nullable = false)
    private UUID appointmentId;

    /**
     * The patient who booked the appointment.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private AppUser patient;

    /**
     * The doctor assigned to the appointment.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    /**
     * Stores the enum as a database string.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.PENDING;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Required by JPA.
     */
    protected Appointment() {
    }

    /**
     * Creates a new pending appointment.
     */
    public Appointment(
            AppUser patient,
            DoctorProfile doctor,
            LocalDate appointmentDate,
            LocalTime startTime,
            LocalTime endTime) {

        if (patient == null) {
            throw new IllegalArgumentException(
                    "Patient is required"
            );
        }

        if (doctor == null) {
            throw new IllegalArgumentException(
                    "Doctor is required"
            );
        }

        if (appointmentDate == null) {
            throw new IllegalArgumentException(
                    "Appointment date is required"
            );
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Appointment times are required"
            );
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time"
            );
        }

        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = Status.PENDING;
    }

    /**
     * Set timestamps when an appointment is created.
     */
    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        createdAt = now;
        updatedAt = now;
    }

    /**
     * Update the modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getAppointmentId() {
        return appointmentId;
    }

    public AppUser getPatient() {
        return patient;
    }

    public DoctorProfile getDoctor() {
        return doctor;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Status getStatus() {
        return status;
    }

    /**
     * Change the appointment status.
     */
    public void setStatus(Status status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Appointment status is required"
            );
        }

        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
