package com.xebia.ums.controller;

import com.xebia.ums.dto.LoginRequestDTO;
import com.xebia.ums.dto.LoginResponseDTO;
import com.xebia.ums.entity.User;
import com.xebia.ums.repository.UserRepository;
import com.xebia.ums.security.JwtTokenProvider;
import com.xebia.ums.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication operations.
 * Provides login endpoint for JWT token generation.
 *
 * Base URL: /api/v1/auth
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    /**
     * Authenticates a user and returns a JWT token.
     * Accessible by: PUBLIC (no authentication required)
     *
     * @param loginRequest email and password credentials
     * @return             LoginResponseDTO with JWT token and user info
     * @throws org.springframework.security.authentication.BadCredentialsException if credentials invalid
     * @throws org.springframework.security.authentication.DisabledException       if account disabled
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        // Get profile picture URL
        String profilePicUrl = userRepository.findById(principal.getId())
                .map(User::getProfilePictureUrl)
                .orElse(null);

        LoginResponseDTO response = LoginResponseDTO.builder()
                .token(jwt)
                .userId(principal.getId())
                .name(principal.getName())
                .email(principal.getEmail())
                .role(principal.getAuthorities().iterator().next().getAuthority()
                        .replace("ROLE_", "").equals("ADMIN")
                        ? com.xebia.ums.entity.UserRole.ADMIN
                        : com.xebia.ums.entity.UserRole.USER)
                .profilePictureUrl(profilePicUrl)
                .build();

        log.info("User logged in: {}", principal.getEmail());
        return ResponseEntity.ok(response);
    }
}
