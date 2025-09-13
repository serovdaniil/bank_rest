package com.example.bankcards.security;

import com.example.bankcards.entity.UserAccount;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

/**
 * Service interface for working with JSON Web Tokens (JWT).
 * <p>
 * Extends {@link JwtDecoder} to provide token decoding and
 * adds methods for token creation and username extraction.
 * </p>
 *
 * <p>Responsibilities include:</p>
 * <ul>
 *     <li>Issuing access and refresh tokens for {@link UserAccount} entities.</li>
 *     <li>Decoding and validating JWT tokens.</li>
 *     <li>Extracting authentication-related claims (e.g., username).</li>
 * </ul>
 *
 * @author Serov Daniil
 * @version 1.0
 */
public interface JwtService extends JwtDecoder {

    /**
     * Creates a new JWT for the given user account.
     *
     * @param account the user account for which the token is created
     * @param ttl     the time-to-live in seconds
     * @return the signed JWT string
     * @throws JwtException if token creation fails
     */
    String create(UserAccount account, long ttl) throws JwtException;

    /**
     * Decodes the given JWT string.
     *
     * @param token the JWT to decode
     * @return the decoded {@link Jwt} instance
     * @throws JwtException if decoding or validation fails
     */
    @Override
    Jwt decode(String token) throws JwtException;

    /**
     * Extracts the username claim from the given JWT string.
     *
     * @param token the JWT string
     * @return the username claim
     * @throws JwtException if extraction fails
     */
    String extractUsername(String token) throws JwtException;

}
