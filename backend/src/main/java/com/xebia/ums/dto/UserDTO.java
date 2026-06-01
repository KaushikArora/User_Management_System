package com.xebia.ums.dto;

import com.xebia.ums.entity.UserRole;
import com.xebia.ums.entity.UserStatus;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for returning user data in API responses.
 * Excludes sensitive information like password hash.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    /** User's unique identifier */
    private Long id;

    /** User's full display name */
    private String name;

    /** User's email address */
    private String email;

    /** User's contact number */
    private String contact;

    /** URL to user's profile picture on Cloudinary */
    private String profilePictureUrl;

    /** User's role in the system */
    private UserRole role;

    /** User's account status */
    private UserStatus status;

    /** Timestamp when account was created */
    private LocalDateTime createdAt;

    /** Timestamp of last profile update */
    private LocalDateTime updatedAt;
}
