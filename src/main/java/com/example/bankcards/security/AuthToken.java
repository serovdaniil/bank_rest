package com.example.bankcards.security;

/**
 * Represents an authentication token issued by the system.
 * <p>
 * Contains the token value, its type, and expiration period in seconds.
 * </p>
 *
 * @param token     Token value.
 * @param type      Token type (e.g., {@code bearer}).
 * @param expiresIn Time to live (in seconds).
 * @author Serov Daniil
 * @version 1.0
 */
public record AuthToken(String token, String type, int expiresIn) {

}
