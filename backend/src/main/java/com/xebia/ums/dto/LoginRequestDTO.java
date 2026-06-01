package com.xebia.ums.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO for authentication login request.
 * Contains email and password for JWT token generation.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

    /** User's email address */
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    /** User's raw password (not hashed) */
    @NotBlank(message = "Password is required")
    private String password;
}
