package com.xebia.ums.exception;

/**
 * Exception thrown when a user attempts to register with an email that is already in use.
 * Results in HTTP 409 Conflict response.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public class DuplicateEmailException extends RuntimeException {

    /**
     * Creates a new DuplicateEmailException with the specified email.
     *
     * @param email the duplicate email address
     */
    public DuplicateEmailException(String email) {
        super("Email already registered: " + email);
    }
}
