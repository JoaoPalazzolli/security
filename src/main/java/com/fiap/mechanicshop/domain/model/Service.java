package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Represents a service that can be performed at the mechanic shop.
 * <p>
 * Services have a base value that can be used as a reference price,
 * though actual pricing may vary per order based on specific circumstances.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "service")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Service {

    /**
     * Unique identifier for the service.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * Service name/description (e.g., "Oil Change", "Brake Pad Replacement").
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * Base price for this service.
     * <p>
     * Precision: 10 digits total, 2 decimal places.
     * Actual charged value may differ based on specific order requirements.
     * </p>
     */
    @Column(name = "base_value", nullable = false, precision = 10, scale = 2)
    private BigDecimal baseValue;
}
