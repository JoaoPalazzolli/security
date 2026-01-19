package com.fiap.mechanicshop.domain.model.enums;

/**
 * Represents the possible statuses of a service order throughout its lifecycle.
 * <p>
 * This enum tracks the progression of an order from initial creation through
 * completion or cancellation.
 * </p>
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
public enum OrderStatus {

    /**
     * Order has been created but work has not yet started.
     */
    PENDING,

    /**
     * Work on the order is currently in progress.
     */
    IN_PROGRESS,

    /**
     * All work on the order has been completed successfully.
     */
    COMPLETED,

    /**
     * The order has been cancelled and will not be completed.
     */
    CANCELLED,

    /**
     * Order is waiting for parts or external dependencies.
     */
    ON_HOLD
}

