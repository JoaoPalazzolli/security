package com.fiap.mechanicshop.domain.model;

import com.fiap.mechanicshop.domain.model.enums.OrderStatus;
import com.fiap.mechanicshop.domain.model.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a service order in the mechanic shop.
 * <p>
 * An order is created for a vehicle and contains services to be performed,
 * parts to be used, and payment information. It tracks the complete lifecycle
 * from creation through completion.
 * </p>
 * <p>
 * <strong>Domain Note:</strong> This is an aggregate root that coordinates
 * services, parts, and payments for a specific vehicle maintenance/repair job.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Data
@Table(name = "\"order\"")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    /**
     * Unique identifier for the order.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * The vehicle this service order is for.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_vehicle"))
    private Vehicle vehicle;

    /**
     * Detailed description of the work to be performed.
     */
    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    /**
     * Current status of the order.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;

    /**
     * Total value of the order including all services and parts.
     * <p>
     * Precision: 10 digits total, 2 decimal places.
     * Should be calculated from order services and parts.
     * </p>
     */
    @Column(name = "total_value", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalValue = BigDecimal.ZERO;

    /**
     * Payment status of the order.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    /**
     * Estimated date when the order will be completed and ready for delivery.
     */
    @Column(name = "estimated_delivery_date")
    private OffsetDateTime estimatedDeliveryDate;

    /**
     * Timestamp when the order was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    /**
     * User who created this order.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", foreignKey = @ForeignKey(name = "fk_order_created_by"))
    private User createdBy;

    /**
     * Timestamp when the order was last updated.
     */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    /**
     * User who last modified this order.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "last_modified_by", foreignKey = @ForeignKey(name = "fk_order_last_modified_by"))
    private User lastModifiedBy;

    /**
     * Services included in this order.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderService> orderServices = new ArrayList<>();

    /**
     * Vehicle parts used in this order.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderVehiclePart> orderVehicleParts = new ArrayList<>();

    /**
     * Payments made for this order.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<OrderPayment> orderPayments = new ArrayList<>();

    /**
     * Lifecycle callback to set creation timestamp.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
    }

    /**
     * Lifecycle callback to update modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}

