package com.xebia.ums.repository;

import com.xebia.ums.entity.User;
import com.xebia.ums.entity.UserRole;
import com.xebia.ums.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA Repository for User entity operations.
 * Provides CRUD, search, filtering, and statistics queries.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their email address.
     *
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a user with the given email already exists.
     *
     * @param email the email to check
     * @return true if email is already registered
     */
    boolean existsByEmail(String email);

    /**
     * Searches users by name, email, or contact with optional role and status filters.
     *
     * @param search search term (matched against name, email, or contact)
     * @param role   optional role filter
     * @param status optional status filter
     * @param pageable pagination parameters
     * @return paginated results matching criteria
     */
    @Query("SELECT u FROM User u WHERE " +
           "(:search IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR u.contact LIKE CONCAT('%', :search, '%')) " +
           "AND (:role IS NULL OR u.role = :role) " +
           "AND (:status IS NULL OR u.status = :status)")
    Page<User> searchUsers(
            @Param("search") String search,
            @Param("role") UserRole role,
            @Param("status") UserStatus status,
            Pageable pageable);

    /**
     * Counts users by their role.
     *
     * @param role the role to count
     * @return number of users with the specified role
     */
    long countByRole(UserRole role);

    /**
     * Counts users by their status.
     *
     * @param status the status to count
     * @return number of users with the specified status
     */
    long countByStatus(UserStatus status);
}
