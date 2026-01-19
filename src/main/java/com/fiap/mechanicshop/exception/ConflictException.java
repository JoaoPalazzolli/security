package com.fiap.mechanicshop.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a request results in a conflict with the current state of a resource.
 *
 * <p>This exception is mapped to HTTP {@code 409 (CONFLICT)} via {@link ResponseStatus}. It is commonly
 * used for scenarios such as:
 * <ul>
 *   <li>Attempting to create a resource that already exists</li>
 *   <li>Violating unique constraints (e.g., duplicated cpfCnpj, phone, name)</li>
 *   <li>Attempting to assign an already-associated entity (e.g., profile already assigned to user)</li>
 * </ul>
 * </p>
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class ConflictException extends RuntimeException {

    /**
     * Creates a new {@code ConflictException} with a custom message.
     *
     * @param message a human-readable description of the conflict
     */
    public ConflictException(String message) {
        super(message);
    }

    /**
     * Creates a new {@code ConflictException} for a duplicated resource/field/value scenario.
     *
     * <p><b>Important:</b> The exception message format is defined by the constructor implementation
     * and should be kept consistent wherever it is used.</p>
     *
     * @param resource the resource name (e.g., {@code "Customer"}, {@code "Profile"})
     * @param field the field that caused the conflict (e.g., {@code "phone"}, {@code "cpfCnpj"}, {@code "name"})
     * @param value the conflicting value
     */
    public ConflictException(String resource, String field, Object value) {
        super(String.format("%s já existe com %s: %s", resource, field, value));
    }
}
