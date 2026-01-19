package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.VehiclePart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repository for VehiclePart entity operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Repository
public interface VehiclePartRepository extends JpaRepository<VehiclePart, UUID> {

    /**
     * Checks if a vehicle part with the given name exists.
     *
     * @param name the part name
     * @return true if exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Checks if a vehicle part with the given name exists, excluding a specific part ID.
     *
     * @param name the part name
     * @param id the part ID to exclude
     * @return true if exists, false otherwise
     */
    boolean existsByNameAndIdNot(String name, UUID id);
}

