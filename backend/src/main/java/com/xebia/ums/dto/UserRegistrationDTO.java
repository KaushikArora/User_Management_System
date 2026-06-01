package com.xebia.ums.dto;

import com.xebia.ums.entity.UserRole;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO for user registration request.
 * Contains all fields required for new user creation with validation constraints.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationDTO {

    /** User's full display name — letters and spaces only, 2-100 chars */
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name must contain only letters and spaces")
    private String name;

    /** User's email — must be valid RFC 5322 format and unique */
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    /** 10-digit Indian mobile number starting with 6-9 */
    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String contact;

    /** Password — min 8 chars, 1 uppercase, 1 digit, 1 special character */
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(
        regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$",
        message = "Password must have at least 1 uppercase letter, 1 digit, and 1 special character"
    )
    private String password;

    /** Must exactly match password field — validated in service layer */
    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    /** User role selection — ADMIN or USER */
    @NotNull(message = "Role is required")
    private UserRole role;
}
