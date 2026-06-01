package com.xebia.ums.exception;

/**
 * Exception thrown when an admin attempts to disable or delete their own account.
 * Results in HTTP 400 Bad Request response.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public class SelfActionException extends RuntimeException {

    /**
     * Creates a new SelfActionException with a descriptive message.
     *
     * @param action the action being prevented (e.g., "disable", "delete")
     */
    public SelfActionException(String action) {
        super("You cannot " + action + " your own account");
    }
}
