package com.xebia.ums.exception;

/**
 * Exception thrown when password and confirm password do not match.
 * Results in HTTP 400 Bad Request response.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public class PasswordMismatchException extends RuntimeException {

    /**
     * Creates a new PasswordMismatchException with default message.
     */
    public PasswordMismatchException() {
        super("Password and confirm password do not match");
    }
}
