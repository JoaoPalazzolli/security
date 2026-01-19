package com.fiap.mechanicshop.repository;

import com.fiap.mechanicshop.domain.model.Profile;
import com.fiap.mechanicshop.domain.model.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Repository for {@link Profile} persistence operations.
 *
 * <p>Provides standard CRUD operations via {@link JpaRepository} and additional queries for:
 * <ul>
 *   <li>Retrieving profiles by their {@link UserRole} name</li>
 *   <li>Updating a profile name by id</li>
 *   <li>Checking existence by name and by profile-user association</li>
 * </ul>
 * </p>
 */
public interface ProfileRepository extends JpaRepository<Profile, UUID> {

    /**
     * Retrieves all profiles whose {@code name} is contained in the provided collection.
     *
     * @param name the collection of profile role names to match
     * @return a {@link Set} containing all matching {@link Profile} entities
     */
    List<Profile> findByNameIn(Collection<UserRole> name);

    /**
     * Updates the {@code name} of a profile identified by its id.
     *
     * <p>This is a bulk update operation and therefore does not load the entity into the persistence
     * context. The return value indicates how many rows were affected.</p>
     *
     * @param id the profile identifier
     * @param name the new profile role name
     * @return the number of rows affected (0 if the profile does not exist)
     */
    @Modifying
    @Query("UPDATE Profile p SET p.name = :name WHERE p.id = :id")
    int updateNameById(UUID id, UserRole name);

    /**
     * Checks whether a profile already exists with the given name.
     *
     * @param name the profile role name to check
     * @return {@code true} if a profile exists with the given name; {@code false} otherwise
     */
    boolean existsByName(UserRole name);

    /**
     * Checks whether a profile is already assigned to a given user.
     *
     * <p>This method relies on the {@code users} association being present in {@link Profile}
     * (e.g., {@code @ManyToMany(mappedBy = "profiles")}).</p>
     *
     * @param id the profile identifier
     * @param userId the user identifier
     * @return {@code true} if the profile is assigned to the user; {@code false} otherwise
     */
    boolean existsByIdAndUsersId(UUID id, UUID userId);
}
