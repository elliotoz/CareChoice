
package com.carechoice.backend.doctor;

import com.carechoice.backend.identity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Represents a doctor's professional profile.
 *
 * Each doctor profile belongs to one application user.
 */
@Entity
@Table(name = "doctor_profiles")
public class DoctorProfile {

    /**
     * Uses the same UUID as the doctor's user account.
     */
    @Id
    @Column(name = "doctor_id")
    private UUID doctorId;

    /**
     * Connects the doctor profile to app_users.
     *
     * @MapsId shares the user's primary key.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "doctor_id", nullable = false)
    private AppUser user;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "specialty", nullable = false, length = 120)
    private String specialty;

    @Column(name = "consultation_minutes", nullable = false)
    private int consultationMinutes = 30;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Required by JPA.
     */
    protected DoctorProfile() {
    }

    /**
     * Creates a doctor profile linked to a user account.
     */
    public DoctorProfile(
            AppUser user,
            String fullName,
            String specialty,
            int consultationMinutes) {

        this.user = user;
        this.fullName = fullName;
        this.specialty = specialty;
        this.consultationMinutes = consultationMinutes;
        this.active = true;
    }

    /**
     * Sets timestamps when the profile is first created.
     */
    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        createdAt = now;
        updatedAt = now;
    }

    /**
     * Updates the modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {

        updatedAt = Instant.now();
    }

    public UUID getDoctorId() {
        return doctorId;
    }

    public AppUser getUser() {
        return user;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public int getConsultationMinutes() {
        return consultationMinutes;
    }

    public void setConsultationMinutes(int consultationMinutes) {
        this.consultationMinutes = consultationMinutes;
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
