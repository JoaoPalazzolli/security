package com.fiap.mechanicshop.domain.model.enums;

/**
 * Represents the payment status of a service order.
 * <p>
 * This enum tracks the financial state of an order, from pending payment
 * through full payment or partial payment scenarios.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
public enum PaymentStatus {

    /**
     * No payment has been made yet.
     */
    PENDING,

    /**
     * A partial payment has been received, but the full amount is still outstanding.
     */
    PARTIAL,

    /**
     * The full payment amount has been received.
     */
    PAID,

    /**
     * Payment was refunded to the customer.
     */
    REFUNDED,

    /**
     * Payment is overdue and has not been received.
     */
    OVERDUE
}

