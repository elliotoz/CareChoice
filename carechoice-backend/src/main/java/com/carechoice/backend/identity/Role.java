package com.carechoice.backend.identity;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {

    // Supported roles in CareChoice
    public enum RoleName {
        PATIENT,
        DOCTOR,
        STAFF,
        ADMIN
    }

    // Primary key mapped to PostgreSQL SMALLINT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Short id;

    // Role name stored as text in PostgreSQL
    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false,
            unique = true, length = 20)
    private RoleName name;

    // Required by JPA
    protected Role() {
    }

    // Constructor for creating a role
    public Role(RoleName name) {
        if (name == null) {
            throw new IllegalArgumentException(
                "Role name cannot be null"
            );
        }
        this.name = name;
    }

    // Getters
    public Short getId() {
        return id;
    }

    public RoleName getName() {
        return name;
    }
}
