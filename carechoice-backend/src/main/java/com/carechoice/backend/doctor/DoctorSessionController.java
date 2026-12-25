package com.carechoice.backend.doctor;

import com.carechoice.backend.identity.AppUser;
import com.carechoice.backend.identity.AppUserRepository;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth/doctor")
public class DoctorSessionController {

    private final AppUserRepository userRepository;
    private final DoctorProfileRepository doctorRepository;

    public DoctorSessionController(
            AppUserRepository userRepository,
            DoctorProfileRepository doctorRepository) {

        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    @GetMapping("/me")
    public DoctorSessionResponse me(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Doctor authentication required"
            );
        }

        boolean isDoctor = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_DOCTOR".equals(authority.getAuthority())
                );

        if (!isDoctor) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Doctor access required"
            );
        }

        AppUser user = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Doctor session is no longer valid"
                ));

        DoctorProfile doctor = doctorRepository
                .findByDoctorIdAndActiveTrue(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Doctor account is inactive"
                ));

        return new DoctorSessionResponse(
                doctor.getDoctorId(),
                user.getEmail(),
                doctor.getFullName(),
                "DOCTOR",
                true
        );
    }

    public record DoctorSessionResponse(
            UUID id,
            String email,
            String fullName,
            String role,
            boolean authenticated
    ) {
    }
}
