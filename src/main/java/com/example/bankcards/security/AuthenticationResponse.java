package com.example.bankcards.security;

import lombok.Getter;
import lombok.Setter;

/**
 * Represents the response returned after an authentication attempt.
 * <p>
 * Contains the authentication status, security tokens, additional
 * information, and session timeout details.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Getter
@Setter
public class AuthenticationResponse {

    /**
     * The status of the authentication attempt.
     */
    private Status status;

    /**
     * The authentication token, provided in case of success.
     */
    private AuthToken token;

    /**
     * The refresh token, provided in case of success.
     */
    private AuthToken refreshToken;

    /**
     * Additional authentication-related information,
     * provided in case of success.
     */
    private AuthInfo info;

    /**
     * The session timeout in seconds.
     */
    private int sessionTimeout;

    /**
     * Possible statuses of the authentication process.
     */
    public enum Status {

        /**
         * Authentication was successful.
         */
        SUCCESS,

        /**
         * Authentication succeeded, but the user must change their password.
         */
        MUST_CHANGE_PASSWORD
    }
}
