package com.carechoice.backend.identity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database operations for CareChoice hospital roles.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Short> {

    // Find a role using its predefined name.
    Optional<Role> findByName(Role.RoleName name);

    // Check whether a role exists in the database.
    boolean existsByName(Role.RoleName name);
}
