package com.example.bankcards.entity;

import java.util.Set;

/**
 * Enumeration representing user roles in the system.
 * Each role is associated with a set of authorities that define
 * the permissions and access levels for users with that role.
 *
 * @author Serov Daniil
 * @version 1.0
 */
public enum UserRole {

    /**
     * Administrator role with full system access.
     * Includes authentication and administrative authorities.
     */
    ADMIN(
            UserAuthority.AUTHENTICATED,
            UserAuthority.ADMINISTRATIVE
    ),

    /**
     * Customer role with standard user access.
     * Includes authentication and customer-specific authorities.
     */
    CUSTOMER(
            UserAuthority.AUTHENTICATED,
            UserAuthority.CUSTOMER
    );

    private final Set<UserAuthority> authorities;

    UserRole(UserAuthority... authorities) {
        this.authorities = Set.of(authorities);
    }

    public Set<UserAuthority> getAuthorities() {
        return authorities;
    }
}