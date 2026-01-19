package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Service entity.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Repository
public interface ServiceRepository extends JpaRepository<Service, UUID> {

    /**
     * Checks if a service with the given name already exists.
     *
     * @param name the service name
     * @return true if exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Checks if a service with the given name exists, excluding a specific service ID.
     * Used for update validation.
     *
     * @param name the service name
     * @param id the service ID to exclude
     * @return true if exists, false otherwise
     */
    boolean existsByNameAndIdNot(String name, UUID id);

    /**
     * Finds services whose names contain the given text, ignoring case.
     * Generates a LIKE %name% search.
     *
     * @param name the (partial) service name to search for
     * @return list of matching services
     */
    List<Service> findByNameContainingIgnoreCase(String name);
}
