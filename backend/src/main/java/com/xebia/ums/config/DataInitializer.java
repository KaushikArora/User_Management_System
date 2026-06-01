package com.xebia.ums.config;

import com.xebia.ums.entity.User;
import com.xebia.ums.entity.UserRole;
import com.xebia.ums.entity.UserStatus;
import com.xebia.ums.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Database initializer that seeds a default admin account on first startup.
 * Only runs in the 'dev' profile.
 *
 * Default admin credentials:
 * - Email: admin@xebia.com
 * - Password: Admin@123
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Seeds default admin and sample users if database is empty.
     *
     * @param args command-line arguments (unused)
     */
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Seeding default users...");

            // Default Admin
            User admin = User.builder()
                    .name("Gs Dwiwedi")
                    .email("admin@xebia.com")
                    .contact("9876543210")
                    .passwordHash(passwordEncoder.encode("Admin@123"))
                    .role(UserRole.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .build();
            userRepository.save(admin);
            log.info("Default admin created: admin@xebia.com / Admin@123");

            // Sample Users
            User user1 = User.builder()
                    .name("Rahul Sharma")
                    .email("rahul@xebia.com")
                    .contact("9123456780")
                    .passwordHash(passwordEncoder.encode("User@1234"))
                    .role(UserRole.USER)
                    .status(UserStatus.ACTIVE)
                    .build();
            userRepository.save(user1);

            User user2 = User.builder()
                    .name("Priya Patel")
                    .email("priya@xebia.com")
                    .contact("8765432109")
                    .passwordHash(passwordEncoder.encode("User@1234"))
                    .role(UserRole.USER)
                    .status(UserStatus.ACTIVE)
                    .build();
            userRepository.save(user2);

            User user3 = User.builder()
                    .name("Amit Kumar")
                    .email("amit@xebia.com")
                    .contact("7654321098")
                    .passwordHash(passwordEncoder.encode("User@1234"))
                    .role(UserRole.USER)
                    .status(UserStatus.DISABLED)
                    .build();
            userRepository.save(user3);

            log.info("Database seeded with {} users", userRepository.count());
        }
    }
}
