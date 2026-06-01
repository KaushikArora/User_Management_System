package com.xebia.ums.service;

import com.xebia.ums.dto.*;
import com.xebia.ums.entity.UserRole;
import com.xebia.ums.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Service interface for user management operations.
 * Handles registration, CRUD, status toggling, and dashboard statistics.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
public interface UserService {

    /**
     * Registers a new user in the system.
     *
     * @param registrationDTO user registration data
     * @param profilePicture  optional profile picture file
     * @return                created user DTO
     * @throws com.xebia.ums.exception.DuplicateEmailException    if email already exists
     * @throws com.xebia.ums.exception.PasswordMismatchException  if passwords don't match
     */
    UserDTO registerUser(UserRegistrationDTO registrationDTO, MultipartFile profilePicture);

    /**
     * Retrieves a user by their ID.
     *
     * @param userId the user ID
     * @return       user DTO
     * @throws com.xebia.ums.exception.UserNotFoundException if user not found
     */
    UserDTO getUserById(Long userId);

    /**
     * Retrieves all users with search, filtering, and pagination.
     *
     * @param search   optional search term
     * @param role     optional role filter
     * @param status   optional status filter
     * @param pageable pagination parameters
     * @return         paginated user DTOs
     */
    Page<UserDTO> getAllUsers(String search, UserRole role, UserStatus status, Pageable pageable);

    /**
     * Updates an existing user's profile.
     *
     * @param userId    target user ID
     * @param updateDTO updated fields
     * @return          updated user DTO
     * @throws com.xebia.ums.exception.UserNotFoundException   if user not found
     * @throws com.xebia.ums.exception.DuplicateEmailException if new email already exists
     */
    UserDTO updateUser(Long userId, UserUpdateDTO updateDTO);

    /**
     * Toggles a user's status between ACTIVE and DISABLED.
     *
     * @param userId        target user ID
     * @param currentUserId the admin performing the action
     * @return              updated user DTO
     * @throws com.xebia.ums.exception.UserNotFoundException if user not found
     * @throws com.xebia.ums.exception.SelfActionException   if admin targets own account
     */
    UserDTO toggleUserStatus(Long userId, Long currentUserId);

    /**
     * Permanently deletes a user and their Cloudinary profile picture.
     *
     * @param userId        target user ID
     * @param currentUserId the admin performing the action
     * @throws com.xebia.ums.exception.UserNotFoundException if user not found
     * @throws com.xebia.ums.exception.SelfActionException   if admin targets own account
     */
    void deleteUser(Long userId, Long currentUserId);

    /**
     * Returns dashboard statistics (total, active, disabled, admin counts).
     *
     * @return map of stat name to count
     */
    Map<String, Long> getDashboardStats();
}
