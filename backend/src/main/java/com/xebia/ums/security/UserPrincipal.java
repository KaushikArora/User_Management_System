package com.xebia.ums.security;

import com.xebia.ums.entity.User;
import com.xebia.ums.entity.UserStatus;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom UserDetails implementation wrapping the User entity.
 * Provides Spring Security with authentication and authorization data.
 *
 * @author Gs Dwiwedi
 * @version 2.0.0
 * @since 2025-01-01
 */
@Getter
public class UserPrincipal implements UserDetails {

    /** The underlying user's ID */
    private final Long id;

    /** The user's email (used as username) */
    private final String email;

    /** The user's BCrypt password hash */
    private final String password;

    /** The user's display name */
    private final String name;

    /** Whether the account is enabled (ACTIVE status) */
    private final boolean enabled;

    /** The user's granted authorities (role-based) */
    private final Collection<? extends GrantedAuthority> authorities;

    /**
     * Constructs a UserPrincipal from a User entity.
     *
     * @param user the User entity
     */
    public UserPrincipal(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPasswordHash();
        this.name = user.getName();
        this.enabled = user.getStatus() == UserStatus.ACTIVE;
        this.authorities = Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
    }

    /**
     * Creates a UserPrincipal from a User entity.
     *
     * @param user the User entity
     * @return     UserPrincipal instance
     */
    public static UserPrincipal create(User user) {
        return new UserPrincipal(user);
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
