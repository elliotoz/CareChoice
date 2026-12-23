package com.carechoice.backend.doctor;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles doctor registration requests.
 *
 * Access to this endpoint will be restricted
 * to authenticated administrators.
 */
@RestController
@RequestMapping("/api/admin/doctors")
public class DoctorRegistrationController {

    private final DoctorRegistrationService registrationService;

    /**
     * Constructor injection.
     */
    public DoctorRegistrationController(
            DoctorRegistrationService registrationService) {

        this.registrationService = registrationService;
    }

    /**
     * Registers a doctor and creates their profile.
     *
     * POST /api/admin/doctors
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorProfileService.DoctorResponse registerDoctor(
            @Valid @RequestBody DoctorRegistrationRequest request) {

        return registrationService.register(request);
    }
}
