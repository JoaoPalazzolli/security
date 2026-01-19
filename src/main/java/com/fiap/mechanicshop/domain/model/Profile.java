package com.fiap.mechanicshop.domain.model;

import com.fiap.mechanicshop.domain.model.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a security profile/role in the system.
 * <p>
 * Profiles define sets of permissions that can be assigned to users.
 * Each profile has an associated access configuration that determines
 * which modules and features the user can access.
 * </p>
 * <p>
 * <strong>DBA Note:</strong> This entity has a 1:1 relationship with AccessProfile.
 * The decision to keep them separate allows for better separation of concerns:
 * Profile manages role identity, while AccessProfile manages granular permissions.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "profile")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"accessProfile", "users"})
@EqualsAndHashCode(exclude = {"accessProfile", "users"})
public class Profile {

    /**
     * Unique identifier for the profile.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * Name of the profile/role (e.g., "Administrator", "Mechanic", "Receptionist").
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false, length = 100)
    private UserRole name;

    /**
     * Access permissions configuration for this profile.
     * <p>
     * One-to-one relationship with AccessProfile defines which system
     * modules and features are accessible to users with this profile.
     * </p>
     */
    @OneToOne(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private AccessProfile accessProfile;

    /**
     * Users who have been assigned this profile.
     */
    @ManyToMany(mappedBy = "profiles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<User> users = new HashSet<>();
}
