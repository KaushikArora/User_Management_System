package com.xebia.ums.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entity class representing a system user.
 * Maps to the 'users' table in PostgreSQL / H2.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 * @see UserRole
 * @see UserStatus
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /** Auto-generated primary key */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User's full display name.
     * Constraints: not blank, min 2 chars, max 100 chars, letters and spaces only.
     */
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Name must contain only letters and spaces")
    @Column(nullable = false)
    private String name;

    /**
     * User's email address. Must be unique across the system.
     * Validated against RFC 5322 standard.
     */
    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * 10-digit Indian mobile number.
     * Must start with 6, 7, 8, or 9.
     */
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    @NotBlank(message = "Contact number is required")
    @Column(nullable = false)
    private String contact;

    /**
     * BCrypt-hashed password.
     * Original constraints (before hashing): min 8 chars,
     * at least 1 uppercase, 1 digit, 1 special character.
     */
    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    private String passwordHash;

    /**
     * Cloudinary URL of the user's profile picture.
     * Null if no picture uploaded.
     */
    @Column(name = "profile_picture_url")
    private String profilePictureUrl;

    /**
     * Cloudinary public ID for the profile picture.
     * Used for deletion via Cloudinary API.
     */
    @Column(name = "profile_picture_public_id")
    private String profilePicturePublicId;

    /**
     * User's role in the system.
     * Determines access permissions.
     *
     * @see UserRole
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    /**
     * Account status — ACTIVE or DISABLED.
     * Disabled users cannot authenticate.
     *
     * @see UserStatus
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    /** Timestamp when account was created */
    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    /** Timestamp of last profile update */
    @Column(name = "updated_at")
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
