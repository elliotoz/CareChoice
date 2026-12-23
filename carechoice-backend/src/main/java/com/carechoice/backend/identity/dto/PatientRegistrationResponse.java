package com.carechoice.backend.identity.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Safe response returned after successful
 * patient account registration.
 *
 * Passwords and password hashes are never included.
 */
public record PatientRegistrationResponse(

    // Unique identifier of the registered patient account
    UUID id,

    // Registered email address
    String email,

    // Whether the email has been verified
    boolean emailVerified,

    // Date and time the account was created
    Instant createdAt

) {
}
