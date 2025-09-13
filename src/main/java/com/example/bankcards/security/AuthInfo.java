package com.example.bankcards.security;

import com.example.bankcards.entity.UserAuthority;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

/**
 * Represents basic user information returned as part of an
 * {@link AuthenticationResponse}.
 * <p>
 * Contains identifiers, personal details, and granted authorities.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Getter
@Setter
public class AuthInfo {

    /**
     * Unique identifier of the user.
     */
    private String id;

    /**
     * Username of the user.
     */
    private String username;

    /**
     * First name of the user.
     */
    private String firstName;

    /**
     * Last name of the user.
     */
    private String lastName;

    /**
     * Authorities granted to the user.
     */
    private Set<UserAuthority> authorities = Set.of();
}
