package com.xebia.ums.exception;

/**
 * Exception thrown when file storage operations fail.
 * Wraps Cloudinary API errors with descriptive messages.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public class FileStorageException extends RuntimeException {

    /**
     * Creates a new FileStorageException with message and cause.
     *
     * @param message descriptive error message
     * @param cause   the underlying exception
     */
    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new FileStorageException with message only.
     *
     * @param message descriptive error message
     */
    public FileStorageException(String message) {
        super(message);
    }
}
