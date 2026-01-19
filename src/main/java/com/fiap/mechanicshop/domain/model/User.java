package com.fiap.mechanicshop.domain.model;

import com.fiap.mechanicshop.domain.model.enums.Permission;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * JPA entity representing an application user and Spring Security principal.
 *
 * <p>This entity implements {@link UserDetails} so it can be used directly by Spring Security.
 * Users are uniquely identified by {@code documentNumber} (e.g., CPF), which is used as the
 * {@link #getUsername()} value for authentication.</p>
 *
 * <p>Authorization is derived from the {@link Profile} set. Each profile contributes:
 * <ul>
 *   <li>a role-like authority based on {@code profile.name}</li>
 *   <li>additional feature permissions based on {@link AccessProfile} flags, mapped to {@link Permission}</li>
 * </ul>
 * </p>
 *
 * <p><b>Database note:</b> {@code document_number} is unique to prevent duplicate accounts.</p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "\"user\"", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_document_number", columnNames = "document_number")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    /**
     * Unique identifier for the user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * Full name of the user.
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Unique document number (e.g., CPF).
     *
     * <p>This field is unique in the database and is used as the authentication "username"
     * returned by {@link #getUsername()}.</p>
     */
    @Column(name = "document_number", nullable = false, unique = true, length = 14)
    private String documentNumber;

    /**
     * Hashed password for authentication.
     *
     * <p>Must never be stored or transmitted in plain text.</p>
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /**
     * Indicates whether this user account is active/enabled.
     *
     * <p>Inactive users should not be able to authenticate.</p>
     */
    @Column(name = "active", nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Timestamp when the user record was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    /**
     * Timestamp when the user record was last updated.
     */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    /**
     * Profiles assigned to this user, which determine roles and feature permissions.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_profile",
            joinColumns = @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_user_profile_user")),
            inverseJoinColumns = @JoinColumn(name = "profile_id", foreignKey = @ForeignKey(name = "fk_user_profile_profile"))
    )
    @Builder.Default
    private Set<Profile> profiles = new HashSet<>();

    /**
     * Builds the collection of authorities granted to this user.
     *
     * <p>Authorities are composed from the user's {@link Profile} entries:
     * <ul>
     *   <li>one authority per profile name (role-like authority)</li>
     *   <li>additional authorities for enabled permissions in {@link AccessProfile}</li>
     * </ul>
     * </p>
     *
     * @return the collection of granted authorities for the authenticated principal
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();

        for (Profile p : this.profiles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + p.getName().name()));

            AccessProfile accessProfile = p.getAccessProfile();

            if (Boolean.TRUE.equals(accessProfile.getMenu())) { authorities.add(new SimpleGrantedAuthority(Permission.MENU.getAuthority())); }
            if (Boolean.TRUE.equals(accessProfile.getVehicle())) { authorities.add(new SimpleGrantedAuthority(Permission.VEHICLE.getAuthority())); }
            if (Boolean.TRUE.equals(accessProfile.getUser())) { authorities.add(new SimpleGrantedAuthority(Permission.USER.getAuthority())); }
            if (Boolean.TRUE.equals(accessProfile.getVehiclePart())) { authorities.add(new SimpleGrantedAuthority(Permission.VEHICLE_PART.getAuthority())); }
            if (Boolean.TRUE.equals(accessProfile.getOrder())) { authorities.add(new SimpleGrantedAuthority(Permission.ORDER.getAuthority())); }
            if (Boolean.TRUE.equals(accessProfile.getServiceOrder())) { authorities.add(new SimpleGrantedAuthority(Permission.SERVICE_ORDER.getAuthority())); }
            if (Boolean.TRUE.equals(accessProfile.getCustomer())) { authorities.add(new SimpleGrantedAuthority(Permission.CUSTOMER.getAuthority())); }
        }

        return authorities;
    }

    /**
     * Automatically sets the creation timestamp before persisting.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Automatically updates the modification timestamp before updating.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    /**
     * Returns the stored (hashed) password used by Spring Security.
     *
     * @return the hashed password
     */
    @Override
    public String getPassword() {
        return this.passwordHash;
    }

    /**
     * Returns the username used by Spring Security.
     *
     * <p>In this application, the username is the user's {@link #documentNumber}.</p>
     *
     * @return the document number used as the username
     */
    @Override
    public String getUsername() {
        return this.documentNumber;
    }

    /**
     * Indicates whether the user is enabled.
     *
     * @return {@code true} if the user is active; {@code false} otherwise
     */
    @Override
    public boolean isEnabled() {
        return this.active;
    }
}
