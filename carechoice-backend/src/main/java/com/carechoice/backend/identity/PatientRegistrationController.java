package com.carechoice.backend.identity;

import com.carechoice.backend.identity.dto.PatientRegistrationRequest;
import com.carechoice.backend.identity.dto.PatientRegistrationResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST API controller for patient registration.
 */
@RestController
@RequestMapping("/api/auth")
public class PatientRegistrationController {

    private final PatientRegistrationService registrationService;

    // Constructor injection
    public PatientRegistrationController(
            PatientRegistrationService registrationService) {

        this.registrationService = registrationService;
    }

    /**
     * Registers a new patient account.
     *
     * Endpoint: POST /api/auth/register
     *
     * Success: HTTP 201 Created
     */
    @PostMapping("/register")
    public ResponseEntity<PatientRegistrationResponse> register(
            @Valid @RequestBody PatientRegistrationRequest request) {

        PatientRegistrationResponse response =
                registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
