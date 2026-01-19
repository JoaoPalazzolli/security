package com.fiap.mechanicshop.exception;

/**
 * Exception thrown for vehicle part-related business rule violations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
public class VehiclePartException extends RuntimeException {

    public VehiclePartException(String message) {
        super(message);
    }

    public VehiclePartException(String message, Throwable cause) {
        super(message, cause);
    }
}

