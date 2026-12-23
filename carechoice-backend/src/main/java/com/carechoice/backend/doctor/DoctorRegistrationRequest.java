package com.carechoice.backend.doctor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Information required to register a doctor.
 */
public record DoctorRegistrationRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 254)
        String email,

        @NotBlank(message = "Password is required")
        @Size(
            min = 6,
            max = 12,
            message = "Password must be 6-12 characters"
        )
        String password,

        @NotBlank(message = "Full name is required")
        @Size(max = 150)
        String fullName,

        @NotBlank(message = "Specialty is required")
        @Size(max = 120)
        String specialty,

        @NotNull(message = "Consultation duration is required")
        @Min(value = 5, message = "Minimum duration is 5 minutes")
        @Max(value = 180, message = "Maximum duration is 180 minutes")
        Integer consultationMinutes

) {
}
