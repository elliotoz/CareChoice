package com.carechoice.backend.identity;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PatientProfileService {

    private final AppUserRepository userRepository;

    public PatientProfileService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public PatientProfileResponse updateFullName(
            String authenticatedEmail,
            String requestedFullName) {

        if (authenticatedEmail == null
                || authenticatedEmail.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        AppUser user = userRepository
                .findByEmailIgnoreCase(authenticatedEmail)
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Patient session is no longer valid"
                ));

        boolean isPatient = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() == Role.RoleName.PATIENT
                );

        if (!isPatient) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Patient access required"
            );
        }

        if (requestedFullName == null
                || requestedFullName.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name is required"
            );
        }

        String fullName = requestedFullName.trim();

        if (fullName.length() > 120) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Full name must not exceed 120 characters"
            );
        }

        user.setFullName(fullName);
        userRepository.saveAndFlush(user);

        return new PatientProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName()
        );
    }

    public record PatientProfileResponse(
            UUID id,
            String email,
            String fullName
    ) {
    }
}
