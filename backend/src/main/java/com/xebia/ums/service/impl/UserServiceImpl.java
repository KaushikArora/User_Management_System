package com.xebia.ums.service.impl;

import com.xebia.ums.dto.*;
import com.xebia.ums.entity.User;
import com.xebia.ums.entity.UserRole;
import com.xebia.ums.entity.UserStatus;
import com.xebia.ums.exception.*;
import com.xebia.ums.mapper.UserMapper;
import com.xebia.ums.repository.UserRepository;
import com.xebia.ums.service.FileStorageService;
import com.xebia.ums.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Implementation of UserService.
 * Handles business logic for user registration, CRUD operations, and dashboard stats.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    /**
     * {@inheritDoc}
     */
    @Override
    public UserDTO registerUser(UserRegistrationDTO registrationDTO, MultipartFile profilePicture) {
        // Validate password match in service layer
        if (!registrationDTO.getPassword().equals(registrationDTO.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        // Check for duplicate email
        if (userRepository.existsByEmail(registrationDTO.getEmail())) {
            throw new DuplicateEmailException(registrationDTO.getEmail());
        }

        // Build user entity
        User user = User.builder()
                .name(registrationDTO.getName().trim())
                .email(registrationDTO.getEmail().trim().toLowerCase())
                .contact(registrationDTO.getContact().trim())
                .passwordHash(passwordEncoder.encode(registrationDTO.getPassword()))
                .role(registrationDTO.getRole())
                .status(UserStatus.ACTIVE)
                .build();

        // Handle profile picture upload
        if (profilePicture != null && !profilePicture.isEmpty()) {
            String imageUrl = fileStorageService.storeFile(profilePicture, "xebia-ums/profiles");
            user.setProfilePictureUrl(imageUrl);

            // Extract and store public ID for later deletion
            if (fileStorageService instanceof CloudinaryFileStorageService cloudinaryService) {
                user.setProfilePicturePublicId(cloudinaryService.extractPublicId(imageUrl));
            }
        }

        User savedUser = userRepository.save(user);
        log.info("User registered successfully: {} (ID: {})", savedUser.getEmail(), savedUser.getId());

        return userMapper.toDTO(savedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
        return userMapper.toDTO(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> getAllUsers(String search, UserRole role, UserStatus status, Pageable pageable) {
        return userRepository.searchUsers(search, role, status, pageable)
                .map(userMapper::toDTO);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserDTO updateUser(Long userId, UserUpdateDTO updateDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // Update name if provided
        if (updateDTO.getName() != null && !updateDTO.getName().isBlank()) {
            user.setName(updateDTO.getName().trim());
        }

        // Update email if provided (check for duplicates)
        if (updateDTO.getEmail() != null && !updateDTO.getEmail().isBlank()) {
            String newEmail = updateDTO.getEmail().trim().toLowerCase();
            if (!newEmail.equals(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
                throw new DuplicateEmailException(newEmail);
            }
            user.setEmail(newEmail);
        }

        // Update contact if provided
        if (updateDTO.getContact() != null && !updateDTO.getContact().isBlank()) {
            user.setContact(updateDTO.getContact().trim());
        }

        // Update role if provided
        if (updateDTO.getRole() != null) {
            user.setRole(updateDTO.getRole());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated: {} (ID: {})", updatedUser.getEmail(), updatedUser.getId());

        return userMapper.toDTO(updatedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserDTO toggleUserStatus(Long userId, Long currentUserId) {
        if (userId.equals(currentUserId)) {
            throw new SelfActionException("disable");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        user.setStatus(user.getStatus() == UserStatus.ACTIVE ? UserStatus.DISABLED : UserStatus.ACTIVE);
        User updatedUser = userRepository.save(user);

        log.info("User status toggled: {} → {} (ID: {})",
                updatedUser.getEmail(), updatedUser.getStatus(), updatedUser.getId());

        return userMapper.toDTO(updatedUser);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteUser(Long userId, Long currentUserId) {
        if (userId.equals(currentUserId)) {
            throw new SelfActionException("delete");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // Clean up Cloudinary profile picture
        if (user.getProfilePicturePublicId() != null) {
            fileStorageService.deleteFileByPublicId(user.getProfilePicturePublicId());
            log.info("Deleted Cloudinary image for user: {}", user.getEmail());
        }

        userRepository.delete(user);
        log.info("User deleted: {} (ID: {})", user.getEmail(), user.getId());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countByStatus(UserStatus.ACTIVE));
        stats.put("disabledUsers", userRepository.countByStatus(UserStatus.DISABLED));
        stats.put("adminUsers", userRepository.countByRole(UserRole.ADMIN));
        stats.put("normalUsers", userRepository.countByRole(UserRole.USER));
        return stats;
    }
}
