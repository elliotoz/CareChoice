package com.carechoice.backend.doctor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import java.time.LocalTime;
import java.util.UUID;

/**
 * Represents a doctor's recurring weekly working hours.
 *
 * Weekdays:
 * 1 = Monday
 * 2 = Tuesday
 * 3 = Wednesday
 * 4 = Thursday
 * 5 = Friday
 * 6 = Saturday
 * 7 = Sunday
 *
 * Working hours use Europe/Istanbul local time.
 */
@Entity
@Table(name = "doctor_availability")
public class DoctorAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "availability_id", nullable = false)
    private UUID availabilityId;

    /**
     * Each availability record belongs to one doctor.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private DoctorProfile doctor;

    @Column(name = "day_of_week", nullable = false)
    private short dayOfWeek;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Required by JPA.
     */
    protected DoctorAvailability() {
    }

    /**
     * Creates a working-hours record for a doctor.
     */
    public DoctorAvailability(
            DoctorProfile doctor,
            int dayOfWeek,
            LocalTime startTime,
            LocalTime endTime) {

        if (doctor == null) {
            throw new IllegalArgumentException(
                    "Doctor is required");
        }

        this.doctor = doctor;

        setDayOfWeek(dayOfWeek);
        setWorkingHours(startTime, endTime);

        this.active = true;
    }

    /**
     * Set creation and modification timestamps.
     */
    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        createdAt = now;
        updatedAt = now;
    }

    /**
     * Update modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getAvailabilityId() {
        return availabilityId;
    }

    public DoctorProfile getDoctor() {
        return doctor;
    }

    public short getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(int dayOfWeek) {

        if (dayOfWeek < 1 || dayOfWeek > 7) {
            throw new IllegalArgumentException(
                    "Day of week must be between 1 and 7");
        }

        this.dayOfWeek = (short) dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    /**
     * Validates and sets the working hours.
     */
    public void setWorkingHours(
            LocalTime startTime,
            LocalTime endTime) {

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start and end times are required");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time");
        }

        this.startTime = startTime;
        this.endTime = endTime;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}