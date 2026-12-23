package com.carechoice.backend.doctor;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Provides doctor information for CareChoice.
 */
@Service
public class DoctorProfileService {

    private final DoctorProfileRepository doctorRepository;

    public DoctorProfileService(
            DoctorProfileRepository doctorRepository) {

        this.doctorRepository = doctorRepository;
    }

    /**
     * Lists active doctors.
     *
     * If a specialty is supplied, only matching
     * doctors are returned.
     */
    @Transactional(readOnly = true)
    public List<DoctorResponse> getActiveDoctors(
            String specialty) {

        List<DoctorProfile> doctors;

        if (specialty == null || specialty.isBlank()) {

            // Return all active doctors.
            doctors = doctorRepository
                    .findByActiveTrueOrderByFullNameAsc();

        } else {

            // Filter doctors by their specialty.
            doctors = doctorRepository
                    .findBySpecialtyIgnoreCaseAndActiveTrueOrderByFullNameAsc(
                            specialty.trim()
                    );
        }

        return doctors.stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Retrieves one active doctor by UUID.
     */
    @Transactional(readOnly = true)
    public DoctorResponse getActiveDoctor(UUID doctorId) {

        DoctorProfile doctor = doctorRepository
                .findByDoctorIdAndActiveTrue(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Doctor not found"
                ));

        return toResponse(doctor);
    }

    /**
     * Converts database information into a safe
     * response for patients.
     *
     * User passwords and other account details
     * are never exposed.
     */
    private DoctorResponse toResponse(DoctorProfile doctor) {

        return new DoctorResponse(
                doctor.getDoctorId(),
                doctor.getFullName(),
                doctor.getSpecialty(),
                doctor.getConsultationMinutes()
        );
    }

    /**
     * Information patients can see about a doctor.
     */
    public record DoctorResponse(
            UUID doctorId,
            String fullName,
            String specialty,
            int consultationMinutes
    ) {
    }
}
