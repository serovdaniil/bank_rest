package com.example.bankcards.security;

/**
 * Service interface for handling authentication-related operations.
 * <p>
 * Provides methods for authenticating users with credentials
 * and refreshing authentication tokens.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
public interface AuthenticationService {

    /**
     * Authenticates a user based on the provided request.
     *
     * @param request the authentication request containing credentials and required authorities
     * @return the authentication response with status, tokens, and additional info
     */
    AuthenticationResponse authenticate(AuthenticationRequest request);

    /**
     * Refreshes the authentication by issuing a new access token
     * based on the provided refresh token.
     *
     * @param refreshToken the refresh token
     * @return the authentication response containing new tokens and status
     */
    AuthenticationResponse refresh(String refreshToken);
}
