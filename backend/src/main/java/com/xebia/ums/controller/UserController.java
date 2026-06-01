package com.xebia.ums.controller;

import com.xebia.ums.dto.UserDTO;
import com.xebia.ums.dto.UserRegistrationDTO;
import com.xebia.ums.dto.UserUpdateDTO;
import com.xebia.ums.entity.UserRole;
import com.xebia.ums.entity.UserStatus;
import com.xebia.ums.security.UserPrincipal;
import com.xebia.ums.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * REST Controller for User Management operations.
 * Provides endpoints for registration, profile management, and admin operations.
 *
 * Base URL: /api/v1/users
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    /**
     * Registers a new user in the system.
     * Accessible by: PUBLIC (no authentication required)
     *
     * @param request        user registration data (name, email, contact, password, role)
     * @param profilePicture optional profile picture file (max 5MB)
     * @return               ResponseEntity with created UserDTO and HTTP 201
     * @throws com.xebia.ums.exception.DuplicateEmailException   if email already registered
     * @throws com.xebia.ums.exception.PasswordMismatchException if passwords don't match
     */
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UserDTO> registerUser(
            @Valid @ModelAttribute UserRegistrationDTO request,
            @RequestParam(required = false) MultipartFile profilePicture) {

        UserDTO createdUser = userService.registerUser(request, profilePicture);
        log.info("New user registered: {}", createdUser.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    /**
     * Retrieves all users with pagination, search, and filtering.
     * Accessible by: UserRole.ADMIN only
     *
     * @param page   page number (0-indexed), default 0
     * @param size   page size, default 20, max 100
     * @param search optional search term (name, email, contact)
     * @param role   optional filter by UserRole
     * @param status optional filter by UserStatus
     * @return       Page of UserDTOs with pagination metadata
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserDTO>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) UserStatus status) {

        size = Math.min(size, 100); // Cap page size
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<UserDTO> users = userService.getAllUsers(search, role, status, pageRequest);

        return ResponseEntity.ok(users);
    }

    /**
     * Retrieves dashboard statistics.
     * Accessible by: UserRole.ADMIN only
     *
     * @return map of stat name to count value
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Long>> getDashboardStats() {
        return ResponseEntity.ok(userService.getDashboardStats());
    }

    /**
     * Retrieves a single user by ID.
     * Accessible by: Authenticated users (admin can view any; user can view own)
     *
     * @param userId target user ID
     * @return       UserDTO with user data
     * @throws com.xebia.ums.exception.UserNotFoundException if userId does not exist
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    /**
     * Updates a user's profile details.
     * Admin can update any user; normal user can only update own profile.
     *
     * @param userId    target user ID
     * @param request   updated fields (name, email, contact, role)
     * @param principal the authenticated user
     * @return          ResponseEntity with updated UserDTO
     * @throws com.xebia.ums.exception.UserNotFoundException   if userId does not exist
     * @throws org.springframework.security.access.AccessDeniedException if non-admin tries to update another user
     */
    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == #principal.id")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UserUpdateDTO request,
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(userService.updateUser(userId, request));
    }

    /**
     * Toggles a user's account status (ACTIVE ↔ DISABLED).
     * Accessible by: UserRole.ADMIN only
     *
     * @param userId    target user ID
     * @param principal the authenticated admin
     * @return          ResponseEntity with updated UserDTO
     * @throws com.xebia.ums.exception.UserNotFoundException if userId does not exist
     * @throws com.xebia.ums.exception.SelfActionException   if admin targets own account
     */
    @PatchMapping("/{userId}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> toggleUserStatus(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(userService.toggleUserStatus(userId, principal.getId()));
    }

    /**
     * Permanently deletes a user from the system.
     * Also removes their Cloudinary profile picture if present.
     * Accessible by: UserRole.ADMIN only
     *
     * @param userId    target user ID
     * @param principal the authenticated admin
     * @return          ResponseEntity with HTTP 204 No Content
     * @throws com.xebia.ums.exception.UserNotFoundException if userId does not exist
     * @throws com.xebia.ums.exception.SelfActionException   if admin targets own account
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserPrincipal principal) {

        userService.deleteUser(userId, principal.getId());
        return ResponseEntity.noContent().build();
    }
}
