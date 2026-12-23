package com.carechoice.backend.identity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = "app_users")
public class AppUser {

    // Primary key: unique ID for each user
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // User login credentials
    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    // Roles assigned to this user
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
    name = "user_roles",
    joinColumns = @JoinColumn(name = "user_id"),
    inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();


    // Account status
    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    // Account timestamps
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    // Required by JPA
    protected AppUser() {
    }

    // Constructor for creating an account
    public AppUser(String email, String passwordHash) {
        setEmail(email);
        this.passwordHash = passwordHash;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    // Setters
    public void setEmail(String email) {
        this.email = email.trim().toLowerCase(Locale.ROOT);
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }

    // Automatically set timestamps when saving a new user
    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    // Update timestamp when modifying a user
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }


// Returns the roles assigned to this user
public Set<Role> getRoles() {
    return Set.copyOf(roles);
}

// Assigns a role to this user
public void addRole(Role role) {
    if (role == null) {
        throw new IllegalArgumentException("Role cannot be null");
    }
    this.roles.add(role);
}

// Removes a role from this user
public void removeRole(Role role) {
    this.roles.remove(role);
}

}
