package com.fiap.mechanicshop.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Represents a payment made towards an order.
 * <p>
 * An order can have multiple payments (e.g., partial payments, installments).
 * This entity tracks each individual payment transaction.
 * </p>
 * <p>
 * <strong>Business Note:</strong> The sum of all payment values for an order
 * should be tracked against the order's total_value to determine payment status.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
@Entity
@Table(name = "order_payment")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPayment {

    /**
     * Unique identifier for the payment.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /**
     * The order this payment is for.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false, foreignKey = @ForeignKey(name = "fk_order_payment_order"))
    private Order order;

    /**
     * Amount of this payment.
     * <p>
     * Precision: 10 digits total, 2 decimal places.
     * </p>
     */
    @Column(name = "\"value\"", nullable = false, precision = 10, scale = 2)
    private BigDecimal value;

    /**
     * Date and time when the payment was made.
     */
    @Column(name = "payment_date", nullable = false)
    private OffsetDateTime paymentDate;

    /**
     * Timestamp when the payment record was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    /**
     * Timestamp when the payment record was last updated.
     */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    /**
     * Lifecycle callback to set creation timestamp.
     */
    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
        updatedAt = OffsetDateTime.now();
        if (paymentDate == null) {
            paymentDate = OffsetDateTime.now();
        }
    }

    /**
     * Lifecycle callback to update modification timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
