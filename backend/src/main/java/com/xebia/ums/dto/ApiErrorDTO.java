package com.xebia.ums.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard API error response DTO.
 * Provides consistent error response structure across all endpoints.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorDTO {

    /** HTTP status code */
    private int status;

    /** Error type identifier */
    private String error;

    /** Human-readable error message */
    private String message;

    /** Request path that caused the error */
    private String path;

    /** Timestamp when error occurred */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /** Field-level validation errors (field name → error message) */
    private Map<String, String> validationErrors;
}
