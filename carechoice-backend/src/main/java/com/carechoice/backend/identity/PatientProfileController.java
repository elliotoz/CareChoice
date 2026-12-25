package com.carechoice.backend.identity;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class PatientProfileController {

    private final PatientProfileService profileService;

    public PatientProfileController(
            PatientProfileService profileService) {

        this.profileService = profileService;
    }

    @PatchMapping("/profile")
    public PatientProfileService.PatientProfileResponse updateProfile(
            Authentication authentication,
            @RequestBody PatientProfileUpdateRequest request) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        boolean isPatient = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_PATIENT".equals(authority.getAuthority())
                );

        if (!isPatient) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Patient access required"
            );
        }

        return profileService.updateFullName(
                authentication.getName(),
                request.fullName()
        );
    }

    public record PatientProfileUpdateRequest(
            String fullName
    ) {
    }
}
