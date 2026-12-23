
package com.carechoice.backend.doctor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Handles database operations for doctor profiles.
 */
@Repository
public interface DoctorProfileRepository
        extends JpaRepository<DoctorProfile, UUID> {

    /**
     * Find all active doctors ordered by name.
     */
    List<DoctorProfile> findByActiveTrueOrderByFullNameAsc();

    /**
     * Find active doctors by specialty.
     *
     * Specialty matching is case-insensitive.
     */
    List<DoctorProfile>
            findBySpecialtyIgnoreCaseAndActiveTrueOrderByFullNameAsc(
                    String specialty
            );

    /**
     * Find an active doctor using their UUID.
     */
    Optional<DoctorProfile> findByDoctorIdAndActiveTrue(
            UUID doctorId
    );
}
