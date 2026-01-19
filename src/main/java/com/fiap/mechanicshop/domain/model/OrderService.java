package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Represents the association between an order and a service.
 * <p>
 * This is a join entity that adds attributes (quantity and value) to the
 * many-to-many relationship between Order and Service. It allows tracking
 * how many times a service is performed and at what price.
 * </p>
 * <p>
 * <strong>DBA Note:</strong> This is correctly modeled as a separate entity
 * rather than a simple @ManyToMany because it carries additional attributes
 * beyond the relationship itself.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "order_service")
@IdClass(OrderService.OrderServiceId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderService {

    /**
     * The order this service belongs to.
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_service_order"))
    private Order order;

    /**
     * The service being performed.
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_service_service"))
    private Service service;

    /**
     * Number of times this service is being performed.
     * <p>
     * For example, if replacing 4 tires, quantity would be 4.
     * </p>
     */
    @Column(name = "quantity", nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    /**
     * Price charged for this service in this specific order.
     * <p>
     * May differ from the base price in the Service entity due to
     * discounts, complexity, or other factors.
     * Precision: 10 digits total, 2 decimal places.
     * </p>
     */
    @Column(name = "\"value\"", nullable = false, precision = 10, scale = 2)
    private BigDecimal value;

    /**
     * Composite primary key class for OrderService.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderServiceId implements Serializable {
        private UUID order;
        private UUID service;
    }
}
