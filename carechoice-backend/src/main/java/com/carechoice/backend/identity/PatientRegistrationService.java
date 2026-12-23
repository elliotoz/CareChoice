package com.carechoice.backend.identity;

import com.carechoice.backend.identity.dto.PatientRegistrationRequest;
import com.carechoice.backend.identity.dto.PatientRegistrationResponse;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles patient account registration.
 */
@Service
public class PatientRegistrationService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection
    public PatientRegistrationService(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a new patient account.
     */
    @Transactional
    public PatientRegistrationResponse register(
            PatientRegistrationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration request is required");
        }

        // Normalize the email address.
        String email = request.email();

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid email address is required");
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        // Prevent invalid direct service calls.
        if (email.length() > 254) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email address is too long");
        }

        String password = request.password();

        /*
         * Allow passwords between 6 and 64 characters.
         *
         * Preserve the 72-byte UTF-8 limit required
         * by the current BCrypt password encoder.
         */
        if (password == null
                || password.length() < 6
                || password.length() > 64
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must be 6-64 characters and at most 72 UTF-8 bytes");
        }

        // Check whether the account already exists.
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email address is already registered");
        }

        // Retrieve the existing PATIENT role.
        Role patientRole = roleRepository
                .findByName(Role.RoleName.PATIENT)
                .orElseThrow(() -> new IllegalStateException(
                        "PATIENT role is missing from the database"));

        // Hash the password before saving.
        String passwordHash = passwordEncoder.encode(password);

        // Create the user account.
        AppUser user = new AppUser(email, passwordHash);

        // Public registration always assigns PATIENT.
        user.addRole(patientRole);

        try {
            // Persist user and role relationship.
            AppUser savedUser = userRepository.saveAndFlush(user);

            // Return safe information only.
            return new PatientRegistrationResponse(
                    savedUser.getId(),
                    savedUser.getEmail(),
                    savedUser.isEmailVerified(),
                    savedUser.getCreatedAt()
            );

        } catch (DataIntegrityViolationException exception) {

            // Handle concurrent duplicate registrations.
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Account registration failed due to a data conflict",
                    exception
            );
        }
    }
}
