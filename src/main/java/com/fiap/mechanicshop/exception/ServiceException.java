package com.fiap.mechanicshop.exception;

/**
 * Exception thrown when there are business rule violations related to Service operations.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}

