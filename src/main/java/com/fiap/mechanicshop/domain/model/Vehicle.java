package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Represents a vehicle registered in the mechanic shop system.
 * <p>
 * Each vehicle belongs to a customer and is uniquely identified by its license plate.
 * A vehicle can have multiple service orders throughout its lifetime.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "vehicle", uniqueConstraints = {
        @UniqueConstraint(name = "uk_vehicle_plate", columnNames = "plate")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {

    /**
     * Unique identifier for the vehicle.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * The customer who owns this vehicle.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_vehicle_customer"))
    private Customer customer;

    /**
     * License plate number.
     * <p>
     * Must be unique across all vehicles in the system.
     * </p>
     */
    @Column(name = "plate", nullable = false, unique = true, length = 10)
    private String plate;

    /**
     * Vehicle manufacturer/brand (e.g., Toyota, Ford, BMW).
     */
    @Column(name = "brand", nullable = false, length = 100)
    private String brand;

    /**
     * Vehicle model name (e.g., Corolla, F-150, X5).
     */
    @Column(name = "model", nullable = false, length = 100)
    private String model;

    /**
     * Manufacturing year of the vehicle.
     */
    @Column(name = "\"year\"", nullable = false)
    private Short year;

    /**
     * Timestamp when the vehicle record was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    /**
     * Timestamp when the vehicle record was last updated.
     */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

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
}
