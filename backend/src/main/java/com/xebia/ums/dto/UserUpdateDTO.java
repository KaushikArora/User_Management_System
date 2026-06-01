package com.xebia.ums.dto;

import com.xebia.ums.entity.UserRole;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO for updating an existing user's profile.
 * All fields are optional — only non-null fields will be updated.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDTO {

    /** Updated name — letters and spaces only, 2-100 chars */
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name must contain only letters and spaces")
    private String name;

    /** Updated email — must be valid and unique */
    @Email(message = "Invalid email format")
    private String email;

    /** Updated contact — valid 10-digit Indian mobile number */
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String contact;

    /** Updated role — only admin can change this */
    private UserRole role;
}
