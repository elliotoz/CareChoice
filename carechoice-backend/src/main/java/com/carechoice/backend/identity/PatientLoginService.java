package com.carechoice.backend.identity;

import com.carechoice.backend.identity.dto.PatientLoginRequest;

import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Authenticates CareChoice patients and administrators.
 */
@Service
public class PatientLoginService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientLoginService(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authenticates a patient.
     *
     * Existing patient login functionality is preserved.
     */
    @Transactional(readOnly = true)
    public AuthenticatedPatient authenticate(
            PatientLoginRequest request) {

        AppUser user = verifyCredentials(request);

        boolean isPatient = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() == Role.RoleName.PATIENT
                );

        if (!isPatient) {
            throw invalidCredentials();
        }

        return new AuthenticatedPatient(
                user.getId(),
                user.getEmail()
        );
    }

    /**
     * Authenticates an administrator.
     *
     * Only accounts with the ADMIN role are accepted.
     */
    @Transactional(readOnly = true)
    public AuthenticatedAdmin authenticateAdmin(
            PatientLoginRequest request) {

        AppUser user = verifyCredentials(request);

        boolean isAdmin = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() == Role.RoleName.ADMIN
                );

        if (!isAdmin) {
            throw invalidCredentials();
        }

        return new AuthenticatedAdmin(
                user.getId(),
                user.getEmail()
        );
    }

    /**
     * Shared credential verification.
     *
     * Checks the email, BCrypt password, and
     * account status before checking the user role.
     */
    private AppUser verifyCredentials(
            PatientLoginRequest request) {

        if (request == null
                || request.email() == null
                || request.password() == null) {

            throw invalidCredentials();
        }

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        AppUser user = userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(this::invalidCredentials);

        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        );

        if (!passwordMatches || !user.isEnabled()) {
            throw invalidCredentials();
        }

        return user;
    }

    /**
     * Avoid revealing whether an account exists
     * or which part of authentication failed.
     */
    private ResponseStatusException invalidCredentials() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Email or password is incorrect"
        );
    }

    /**
     * Authenticated patient information.
     */
    public record AuthenticatedPatient(
            UUID id,
            String email
    ) {
    }

    /**
     * Authenticated administrator information.
     */
    public record AuthenticatedAdmin(
            UUID id,
            String email
    ) {
    }
}
