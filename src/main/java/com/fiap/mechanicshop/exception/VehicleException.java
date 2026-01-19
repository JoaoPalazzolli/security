package com.fiap.mechanicshop.exception;

/**
 * Exception thrown for vehicle-related business rule violations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
public class VehicleException extends RuntimeException {

    public VehicleException(String message) {
        super(message);
    }

    public VehicleException(String message, Throwable cause) {
        super(message, cause);
    }
}

