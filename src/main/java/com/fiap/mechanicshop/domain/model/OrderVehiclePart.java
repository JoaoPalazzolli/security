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
 * Represents the association between an order and a vehicle part.
 * <p>
 * This join entity tracks which parts are used in which orders, along with
 * the quantity used and the price charged. This is essential for inventory
 * management and accurate billing.
 * </p>
 * <p>
 * <strong>DBA Note:</strong> Modeled as a separate entity (not @ManyToMany)
 * because it carries additional business attributes (quantity and value).
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "order_vehicle_part")
@IdClass(OrderVehiclePart.OrderVehiclePartId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderVehiclePart {

    /**
     * The order this part is used in.
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_vehicle_part_order"))
    private Order order;

    /**
     * The vehicle part being used.
     */
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_part_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_vehicle_part_vehicle_part"))
    private VehiclePart vehiclePart;

    /**
     * Quantity of this part used in the order.
     * <p>
     * Should be deducted from the VehiclePart stock_quantity when the order is confirmed.
     * </p>
     */
    @Column(name = "quantity", nullable = false)
    @Builder.Default
    private Integer quantity = 1;

    /**
     * Price charged for this part in this specific order.
     * <p>
     * May differ from the base price due to discounts or market conditions.
     * Precision: 10 digits total, 2 decimal places.
     * </p>
     */
    @Column(name = "\"value\"", nullable = false, precision = 10, scale = 2)
    private BigDecimal value;

    /**
     * Composite primary key class for OrderVehiclePart.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderVehiclePartId implements Serializable {
        private UUID order;
        private UUID vehiclePart;
    }
}
