package com.carechoice.backend.identity;

import com.carechoice.backend.doctor.DoctorProfile;
import com.carechoice.backend.doctor.DoctorProfileRepository;
import com.carechoice.backend.identity.dto.PatientLoginRequest;

import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PatientLoginService {

    private final AppUserRepository userRepository;
    private final DoctorProfileRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientLoginService(
            AppUserRepository userRepository,
            DoctorProfileRepository doctorRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
    }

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

    @Transactional(readOnly = true)
    public AuthenticatedDoctor authenticateDoctor(
            PatientLoginRequest request) {

        AppUser user = verifyCredentials(request);

        boolean isDoctor = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() == Role.RoleName.DOCTOR
                );

        if (!isDoctor) {
            throw invalidCredentials();
        }

        DoctorProfile doctor = doctorRepository
                .findByDoctorIdAndActiveTrue(user.getId())
                .orElseThrow(this::invalidCredentials);

        return new AuthenticatedDoctor(
                user.getId(),
                user.getEmail(),
                doctor.getFullName()
        );
    }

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

    private ResponseStatusException invalidCredentials() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Email or password is incorrect"
        );
    }

    public record AuthenticatedPatient(
            UUID id,
            String email
    ) {
    }

    public record AuthenticatedAdmin(
            UUID id,
            String email
    ) {
    }

    public record AuthenticatedDoctor(
            UUID id,
            String email,
            String fullName
    ) {
    }
}
