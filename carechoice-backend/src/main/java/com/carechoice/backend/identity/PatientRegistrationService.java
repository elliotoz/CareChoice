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

        // Validate and normalize the patient's full name.
        String fullName = request.fullName();

        if (fullName == null || fullName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name is required");
        }

        fullName = fullName.trim();

        if (fullName.length() > 120) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name must not exceed 120 characters");
        }

        // Validate and normalize the email address.
        String email = request.email();

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid email address is required");
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 254) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email address is too long");
        }

        // Validate password length and BCrypt byte limit.
        String password = request.password();

        if (password == null
                || password.length() < 6
                || password.length() > 64
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must be 6-64 characters and at most 72 UTF-8 bytes");
        }

        // Prevent duplicate patient accounts.
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email address is already registered");
        }

        // Retrieve the PATIENT role.
        Role patientRole = roleRepository
                .findByName(Role.RoleName.PATIENT)
                .orElseThrow(() -> new IllegalStateException(
                        "PATIENT role is missing from the database"));

        // Hash the password before saving.
        String passwordHash = passwordEncoder.encode(password);

        // Create the patient account.
        AppUser user = new AppUser(email, passwordHash);

        // Save the patient's full name.
        user.setFullName(fullName);

        // Assign the PATIENT role.
        user.addRole(patientRole);

        try {
            AppUser savedUser = userRepository.saveAndFlush(user);

            return new PatientRegistrationResponse(
                    savedUser.getId(),
                    savedUser.getEmail(),
                    savedUser.isEmailVerified(),
                    savedUser.getCreatedAt()
            );

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Account registration failed due to a data conflict",
                    exception);
        }
    }
}
