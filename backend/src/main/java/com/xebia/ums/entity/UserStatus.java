package com.xebia.ums.entity;

/**
 * Enumeration representing the account status of a user.
 * Disabled users cannot authenticate or access the system.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public enum UserStatus {
    /** Account is active and user can authenticate */
    ACTIVE,
    /** Account is disabled by administrator */
    DISABLED
}
