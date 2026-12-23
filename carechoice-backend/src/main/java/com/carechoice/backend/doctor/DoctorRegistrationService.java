package com.carechoice.backend.doctor;

import com.carechoice.backend.identity.AppUser;
import com.carechoice.backend.identity.AppUserRepository;
import com.carechoice.backend.identity.Role;
import com.carechoice.backend.identity.RoleRepository;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles doctor account registration.
 */
@Service
public class DoctorRegistrationService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DoctorProfileRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorRegistrationService(
            AppUserRepository userRepository,
            RoleRepository roleRepository,
            DoctorProfileRepository doctorRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a doctor account and professional profile.
     * Both records are saved in one transaction.
     */
    @Transactional
    public DoctorProfileService.DoctorResponse register(
            DoctorRegistrationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Doctor registration request is required");
        }

        // Validate email.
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

        // Validate password: 6-12 characters.
        String password = request.password();

        if (password == null
                || password.length() < 6
                || password.length() > 12) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must be 6-12 characters");
        }

        // Validate doctor's full name.
        String fullName = request.fullName();

        if (fullName == null
                || fullName.isBlank()
                || fullName.trim().length() > 150) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A full name of at most 150 characters is required");
        }

        fullName = fullName.trim();

        // Validate medical specialty.
        String specialty = request.specialty();

        if (specialty == null
                || specialty.isBlank()
                || specialty.trim().length() > 120) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A specialty of at most 120 characters is required");
        }

        specialty = specialty.trim();

        // Validate consultation duration.
        Integer consultationMinutes =
                request.consultationMinutes();

        if (consultationMinutes == null
                || consultationMinutes < 5
                || consultationMinutes > 180) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Consultation duration must be between 5 and 180 minutes");
        }

        // Prevent duplicate accounts.
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email address is already registered");
        }

        // Get DOCTOR role.
        Role doctorRole = roleRepository
                .findByName(Role.RoleName.DOCTOR)
                .orElseThrow(() -> new IllegalStateException(
                        "DOCTOR role is missing from the database"));

        // Hash password using the existing BCrypt encoder.
        String passwordHash = passwordEncoder.encode(password);

        // Create doctor account.
        AppUser user = new AppUser(email, passwordHash);
        user.addRole(doctorRole);

        try {

            AppUser savedUser =
                    userRepository.saveAndFlush(user);

            // Create professional profile.
            DoctorProfile profile = new DoctorProfile(
                    savedUser,
                    fullName,
                    specialty,
                    consultationMinutes
            );

            DoctorProfile savedProfile =
                    doctorRepository.saveAndFlush(profile);

            // Return doctor information without password.
            return new DoctorProfileService.DoctorResponse(
                    savedUser.getId(),
                    savedProfile.getFullName(),
                    savedProfile.getSpecialty(),
                    savedProfile.getConsultationMinutes()
            );

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Doctor registration failed due to a data conflict",
                    exception
            );
        }
    }
}
