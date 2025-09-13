package com.example.bankcards.security;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.exception.ObjectNotFoundException;
import com.example.bankcards.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

/**
 * Default implementation of {@link AuthenticationService}.
 * <p>
 * Provides authentication logic using {@link AuthenticationProvider},
 * {@link UserAccountRepository}, and {@link JwtService}. Supports
 * credential-based authentication and refresh token flow.
 * </p>
 *
 * <p><b>Features:</b></p>
 * <ul>
 *     <li>Authenticates user by username and password</li>
 *     <li>Validates required authorities</li>
 *     <li>Generates access and refresh tokens</li>
 *     <li>Handles session timeout and login timestamp updates</li>
 * </ul>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    /**
     * Token type used in authentication responses.
     */
    private static final String AUTH_TOKEN_TYPE = "bearer";

    /**
     * Access token time-to-live (in seconds).
     */
    private static final int AUTH_TOKEN_TTL = (int) TimeUnit.MINUTES.toSeconds(22);

    /**
     * Refresh token time-to-live (in seconds).
     */
    private static final int REF_TOKEN_TTL = (int) TimeUnit.MINUTES.toSeconds(90);

    /**
     * Session timeout (in seconds).
     */
    private static final int SESSION_TIMEOUT = (int) TimeUnit.MINUTES.toSeconds(45);

    /**
     * Provider used to authenticate user credentials.
     */
    @Qualifier("userCredentialsAuthenticationProvider")
    private final AuthenticationProvider authenticationProvider;

    /**
     * Repository for accessing user accounts.
     */
    private final UserAccountRepository userAccountRepository;

    /**
     * Service for working with JWT tokens.
     */
    private final JwtService jwtService;

    /**
     * Performs authentication based on the provided request.
     *
     * @param request the authentication request
     * @return the authentication response with tokens and user info
     */
    @Override
    @Transactional
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        UserAccount account = checkCredentials(request);
        userAccountRepository.saveAndFlush(account);
        return onSuccessAuth(account, true);
    }

    /**
     * Issues new tokens based on the provided refresh token.
     *
     * @param refreshToken the refresh token
     * @return the authentication response with refreshed tokens
     * @throws InsufficientAuthenticationException if the refresh token is invalid
     */
    @Override
    public AuthenticationResponse refresh(String refreshToken) {
        Jwt token;
        try {
            token = jwtService.decode(refreshToken);
        } catch (JwtException e) {
            throw new InsufficientAuthenticationException("Invalid refresh token", e);
        }

        String userId = token.getSubject();
        UserAccount account = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException("User not found"));

        return onSuccessAuth(account, false);
    }

    /**
     * Validates user credentials and checks required authorities.
     *
     * @param request the authentication request
     * @return the authenticated user account
     * @throws AccessDeniedException if the user lacks required authorities
     */
    private UserAccount checkCredentials(AuthenticationRequest request) {
        UsernamePasswordAuthenticationToken credentials =
                new UsernamePasswordAuthenticationToken(request.username(), request.password());
        Authentication authentication = authenticationProvider.authenticate(credentials);

        UserDetailsAdapter userDetails = (UserDetailsAdapter) authentication.getPrincipal();
        UserAccount account = userDetails.getAccount();

        if (!account.getRole().getAuthorities().containsAll(request.requiredAuthorities())) {
            throw new AccessDeniedException("User doesn't have any applicable authorities!");
        }

        return account;
    }

    /**
     * Builds a successful authentication response and optionally updates the login timestamp.
     *
     * @param account         the authenticated user account
     * @param updateTimestamp whether to update the login timestamp
     * @return the authentication response
     */
    private AuthenticationResponse onSuccessAuth(UserAccount account, boolean updateTimestamp) {
        if (updateTimestamp) {
            userAccountRepository.updateLoginTimestamp(account.getId(), Instant.now());
            log.debug("Authenticated as: {}", account.getUsername());
        }

        String token = jwtService.create(account, AUTH_TOKEN_TTL);
        String refreshToken = jwtService.create(account, REF_TOKEN_TTL);

        AuthenticationResponse response = new AuthenticationResponse();
        response.setStatus(AuthenticationResponse.Status.SUCCESS);
        response.setToken(new AuthToken(token, AUTH_TOKEN_TYPE, AUTH_TOKEN_TTL));
        response.setRefreshToken(new AuthToken(refreshToken, AUTH_TOKEN_TYPE, REF_TOKEN_TTL));
        response.setInfo(toAuthInfo(account));
        response.setSessionTimeout(SESSION_TIMEOUT);
        return response;
    }

    /**
     * Converts a {@link UserAccount} into an {@link AuthInfo} object.
     *
     * @param account the user account
     * @return authentication info for the user
     */
    private AuthInfo toAuthInfo(UserAccount account) {
        AuthInfo result = new AuthInfo();

        result.setId(account.getId());
        result.setUsername(account.getUsername());
        result.setFirstName(account.getFirstName());
        result.setLastName(account.getLastName());
        result.setAuthorities(account.getRole().getAuthorities());

        return result;
    }
}
