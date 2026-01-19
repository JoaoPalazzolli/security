package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.AccessProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repository for {@link AccessProfile} persistence operations.
 *
 * <p>Provides standard CRUD methods via {@link JpaRepository} for managing
 * {@link AccessProfile} entities.</p>
 */
public interface AccessProfileRepository extends JpaRepository<AccessProfile, UUID> {
}
