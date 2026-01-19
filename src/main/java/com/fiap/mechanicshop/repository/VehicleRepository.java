package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Vehicle entity operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {

    /**
     * Finds a vehicle by its license plate.
     *
     * @param plate the license plate
     * @return an Optional containing the vehicle if found
     */
    Optional<Vehicle> findByPlate(String plate);

    /**
     * Checks if a vehicle with the given plate exists.
     *
     * @param plate the license plate
     * @return true if exists, false otherwise
     */
    boolean existsByPlate(String plate);

    /**
     * Checks if a vehicle with the given plate exists, excluding a specific vehicle ID.
     *
     * @param plate the license plate
     * @param id the vehicle ID to exclude
     * @return true if exists, false otherwise
     */
    boolean existsByPlateAndIdNot(String plate, UUID id);

    /**
     * Finds all vehicles belonging to a specific customer.
     *
     * @param customerId the customer ID
     * @return list of vehicles
     */
    List<Vehicle> findAllByCustomerId(UUID customerId);
}
