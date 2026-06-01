package com.xebia.ums.exception;

/**
 * Exception thrown when a requested user is not found in the system.
 * Results in HTTP 404 Not Found response.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public class UserNotFoundException extends RuntimeException {

    /**
     * Creates a new UserNotFoundException for the given user ID.
     *
     * @param userId the ID of the user that was not found
     */
    public UserNotFoundException(Long userId) {
        super("User not found with ID: " + userId);
    }

    /**
     * Creates a new UserNotFoundException for the given email.
     *
     * @param email the email of the user that was not found
     */
    public UserNotFoundException(String email) {
        super("User not found with email: " + email);
    }
}
