package com.xebia.ums.dto;

import com.xebia.ums.entity.UserRole;
import lombok.*;

/**
 * DTO for authentication login response.
 * Contains the JWT token and basic user information.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    /** JWT access token */
    private String token;

    /** Token type — always "Bearer" */
    @Builder.Default
    private String tokenType = "Bearer";

    /** Authenticated user's ID */
    private Long userId;

    /** Authenticated user's name */
    private String name;

    /** Authenticated user's email */
    private String email;

    /** Authenticated user's role */
    private UserRole role;

    /** URL to user's profile picture */
    private String profilePictureUrl;
}
