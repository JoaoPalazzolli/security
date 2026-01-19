package com.fiap.mechanicshop.exception;

/**
 * Exception thrown when a requested resource is not found.
 *
 * @author Mechanic Shop Team
 * @since 1.0.0
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, String field, Object value) {
        super(String.format("%s não encontrado(a) com %s: %s", resource, field, value));
    }
}

