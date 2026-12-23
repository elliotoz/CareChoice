package com.carechoice.backend.doctor;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Provides doctor information through REST endpoints.
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorProfileController {

    private final DoctorProfileService doctorService;

    public DoctorProfileController(
            DoctorProfileService doctorService) {

        this.doctorService = doctorService;
    }

    /**
     * Lists active doctors.
     *
     * Example:
     * GET /api/doctors
     * GET /api/doctors?specialty=Cardiology
     */
    @GetMapping
    public List<DoctorProfileService.DoctorResponse> getDoctors(
            @RequestParam(required = false) String specialty) {

        return doctorService.getActiveDoctors(specialty);
    }

    /**
     * Retrieves one active doctor by ID.
     *
     * Example:
     * GET /api/doctors/{doctorId}
     */
    @GetMapping("/{doctorId}")
    public DoctorProfileService.DoctorResponse getDoctor(
            @PathVariable UUID doctorId) {

        return doctorService.getActiveDoctor(doctorId);
    }
}
