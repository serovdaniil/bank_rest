package com.example.bankcards.security;

import com.example.bankcards.entity.UserAuthority;

import java.util.Set;

/**
 * Represents an authentication request containing user credentials
 * and a set of required authorities.
 * <p>
 * This object is typically used for validating login attempts and
 * checking whether the user has sufficient permissions for a given action.
 * </p>
 *
 * @param username            Username of the user attempting authentication.
 * @param password            Password of the user attempting authentication.
 * @param requiredAuthorities Set of required authorities that must be satisfied for successful authentication.
 * @author Serov Daniil
 * @version 1.0
 */
public record AuthenticationRequest(String username, String password, Set<UserAuthority> requiredAuthorities) {

}
