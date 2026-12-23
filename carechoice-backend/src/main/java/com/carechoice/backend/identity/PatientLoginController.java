package com.carechoice.backend.identity;

import com.carechoice.backend.identity.dto.PatientLoginRequest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.server.ResponseStatusException;

/**
 * Handles CareChoice patient and administrator login.
 */
@RestController
@RequestMapping("/api/auth")
public class PatientLoginController {

    private final PatientLoginService loginService;
    private final AppUserRepository userRepository;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public PatientLoginController(
            PatientLoginService loginService,
            AppUserRepository userRepository) {

        this.loginService = loginService;
        this.userRepository = userRepository;
    }

    /**
     * Returns the CSRF token for protected requests.
     */
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {
        return csrfToken;
    }

    /**
     * Existing patient login.
     *
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<PatientLoginResponse> login(
            @Valid @RequestBody PatientLoginRequest loginRequest,
            HttpServletRequest request,
            HttpServletResponse response) {

        PatientLoginService.AuthenticatedPatient patient =
                loginService.authenticate(loginRequest);

        createSession(
                patient.email(),
                "PATIENT",
                request,
                response
        );

        return ResponseEntity.ok(
                new PatientLoginResponse(
                        patient.id(),
                        patient.email(),
                        "PATIENT",
                        "Login successful"
                )
        );
    }

    /**
     * Administrator login.
     *
     * POST /api/auth/admin/login
     */
    @PostMapping("/admin/login")
    public ResponseEntity<PatientLoginResponse> adminLogin(
            @Valid @RequestBody PatientLoginRequest loginRequest,
            HttpServletRequest request,
            HttpServletResponse response) {

        // Verify credentials and ADMIN role.
        PatientLoginService.AuthenticatedAdmin admin =
                loginService.authenticateAdmin(loginRequest);

        // Create administrator session.
        createSession(
                admin.email(),
                "ADMIN",
                request,
                response
        );

        return ResponseEntity.ok(
                new PatientLoginResponse(
                        admin.id(),
                        admin.email(),
                        "ADMIN",
                        "Login successful"
                )
        );
    }

    /**
     * Creates an authenticated HTTP session.
     *
     * Shared by patient and administrator login.
     */
    private void createSession(
            String email,
            String role,
            HttpServletRequest request,
            HttpServletResponse response) {

        Authentication authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        email,
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + role
                                )
                        )
                );

        SecurityContext securityContext =
                SecurityContextHolder.createEmptyContext();

        securityContext.setAuthentication(authentication);

        // Prevent session fixation.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        } else {
            request.getSession(true);
        }

        SecurityContextHolder.setContext(securityContext);

        // Save authentication in the HTTP session.
        securityContextRepository.saveContext(
                securityContext,
                request,
                response
        );
    }

    /**
     * Returns the currently authenticated patient.
     *
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<PatientSessionResponse> me(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required"
            );
        }

        AppUser user = userRepository
                .findByEmailIgnoreCase(authentication.getName())
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Session is no longer valid"
                ));

        return ResponseEntity.ok(
                new PatientSessionResponse(
                        user.getId(),
                        user.getEmail(),
                        "PATIENT",
                        true
                )
        );
    }

    /**
     * Safe response after successful login.
     */
    public record PatientLoginResponse(
            UUID id,
            String email,
            String role,
            String message
    ) {
    }

    /**
     * Existing patient session response.
     */
    public record PatientSessionResponse(
            UUID id,
            String email,
            String role,
            boolean authenticated
    ) {
    }
}
