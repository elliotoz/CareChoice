package com.carechoice.backend.identity;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database operations for CareChoice user accounts.
 */
@Repository
public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    // Find a user by email, ignoring uppercase/lowercase differences.
    Optional<AppUser> findByEmailIgnoreCase(String email);

    // Check whether an email address is already registered.
    boolean existsByEmailIgnoreCase(String email);
}
