package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link Customer} persistence operations.
 *
 * <p>Provides standard CRUD methods via {@link JpaRepository} and custom queries for loading
 * customers with associated relationships when needed.</p>
 */
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    /**
     * Retrieves a customer by id and eagerly loads its related {@code user} and {@code vehicles}.
     *
     * <p>This method uses {@code JOIN FETCH} to avoid lazy-loading issues and reduce the number of
     * additional queries when customer details require the associated user and vehicle data.</p>
     *
     * @param id the customer identifier
     * @return an {@link Optional} containing the {@link Customer} if found; otherwise empty
     */
    @Query("""
                SELECT DISTINCT c
                FROM Customer c
                LEFT JOIN FETCH c.vehicles
                LEFT JOIN FETCH c.user
                WHERE c.id = :id
            """)
    Optional<Customer> findByIdWithUserAndVehicles(UUID id);

    /**
     * Checks whether a customer already exists with the given phone number.
     *
     * @param phone the phone number to check
     * @return {@code true} if a customer exists with the given phone; {@code false} otherwise
     */
    boolean existsByPhone(String phone);

    /**
     * Checks whether a customer already exists with the given CPF/CNPJ.
     *
     * @param cpfCnpj the CPF/CNPJ to check
     * @return {@code true} if a customer exists with the given CPF/CNPJ; {@code false} otherwise
     */
    boolean existsByCpfCnpj(String cpfCnpj);
}
