package com.carechoice.backend.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Data required to register a new patient account.
 */
public record PatientRegistrationRequest(

    @NotBlank(message = "Full name is required")
    @Size(
        max = 120,
        message = "Full name must not exceed 120 characters"
    )
    String fullName,

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 254, message = "Email is too long")
    String email,

    @NotBlank(message = "Password is required")
    @Size(
        min = 6,
        max = 64,
        message = "Password must be between 6 and 64 characters"
    )
    String password

) {
}
