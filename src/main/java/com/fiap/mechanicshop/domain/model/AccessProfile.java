package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Defines granular access permissions for a profile.
 * <p>
 * This entity maps 1:1 with Profile and specifies which system modules
 * and features are accessible to users with that profile.
 * </p>
 * <p>
 * <strong>DBA Rationale:</strong> Keeping access permissions separate from Profile
 * allows for cleaner domain modeling and makes it easier to audit and modify
 * permissions without affecting the core profile identity. The 1:1 relationship
 * ensures each profile has exactly one permission configuration.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Data
@Table(name = "access_profile")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccessProfile {

    /**
     * Primary key that is also a foreign key to the profile table.
     * <p>
     * This implements a shared primary key strategy for the 1:1 relationship.
     * </p>
     */
    @Id
    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    /**
     * The profile this access configuration belongs to.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "profile_id", foreignKey = @ForeignKey(name = "fk_access_profile_profile"))
    private Profile profile;

    /**
     * Permission to access the menu/dashboard module.
     */
    @Column(name = "menu", nullable = false)
    @Builder.Default
    private Boolean menu = false;

    /**
     * Permission to access the vehicle management module.
     */
    @Column(name = "vehicle", nullable = false)
    @Builder.Default
    private Boolean vehicle = false;

    /**
     * Permission to access the user management module.
     */
    @Column(name = "\"user\"", nullable = false)
    @Builder.Default
    private Boolean user = false;

    /**
     * Permission to access the vehicle parts inventory module.
     */
    @Column(name = "vehicle_part", nullable = false)
    @Builder.Default
    private Boolean vehiclePart = false;

    /**
     * Permission to access the order management module.
     */
    @Column(name = "\"order\"", nullable = false)
    @Builder.Default
    private Boolean order = false;

    /**
     * Permission to access the service order execution module.
     */
    @Column(name = "service_order", nullable = false)
    @Builder.Default
    private Boolean serviceOrder = false;

    /**
     * Permission to access the customer management module.
     */
    @Column(name = "customer", nullable = false)
    @Builder.Default
    private Boolean customer = false;
}

