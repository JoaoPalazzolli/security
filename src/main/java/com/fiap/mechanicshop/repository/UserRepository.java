package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link User} persistence operations.
 *
 * <p>Provides basic CRUD operations via {@link JpaRepository} and custom queries for user lookup.</p>
 *
 * <p><b>Performance note:</b> This repository includes a query that fetches user profiles and their
 * access profile in the same query (using {@code JOIN FETCH}) to avoid lazy-loading issues and
 * reduce the number of database round-trips when building authorities.</p>
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Finds a user by document number and eagerly loads related authorization data.
     *
     * <p>This query:
     * <ul>
     *   <li>Searches by {@code documentNumber}</li>
     *   <li>Fetches {@code profiles} and each profile's {@code accessProfile}</li>
     *   <li>Uses {@code DISTINCT} to prevent duplicate {@link User} rows caused by joins</li>
     * </ul>
     * </p>
     *
     * @param documentNumber the document number to search for (e.g., CPF)
     * @return an {@link Optional} containing the {@link User} if found, or empty otherwise
     */
    @Query("""
                SELECT DISTINCT u
                FROM User u
                LEFT JOIN FETCH u.profiles p
                LEFT JOIN FETCH p.accessProfile ap
                WHERE u.documentNumber = :documentNumber
            """)
    Optional<User> findUserByDocumentNumber(String documentNumber);

}
