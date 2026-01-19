package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Represents a vehicle part/component available in the shop's inventory.
 * <p>
 * Parts have stock quantity tracking and a base price that can be used
 * when adding parts to service orders.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "vehicle_part")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehiclePart {

    /**
     * Unique identifier for the vehicle part.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * Name/description of the part (e.g., "Air Filter", "Spark Plug", "Brake Disc").
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Current quantity available in stock.
     * <p>
     * Should be updated when parts are used in orders or restocked.
     * </p>
     */
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    /**
     * Base price per unit of this part.
     * <p>
     * Precision: 10 digits total, 2 decimal places.
     * </p>
     */
    @Column(name = "base_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseValue;
}
