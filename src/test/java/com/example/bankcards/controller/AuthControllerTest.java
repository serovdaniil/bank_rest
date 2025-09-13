package com.example.bankcards.controller;

import com.example.bankcards.dto.AuthRequestDto;
import com.example.bankcards.dto.AuthResponseDto;
import com.example.bankcards.entity.UserAuthority;
import com.example.bankcards.security.AuthInfo;
import com.example.bankcards.security.AuthToken;
import com.example.bankcards.security.AuthenticationResponse;
import com.example.bankcards.security.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthController}.
 * <p>
 * Tests the login and refresh token endpoints using Mockito for mocking
 * the {@link AuthenticationService}.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthController authController;

    private AuthRequestDto authRequest;

    /**
     * Sets up a default authentication request before each test.
     */
    @BeforeEach
    void setUp() {
        authRequest = new AuthRequestDto();
        authRequest.setUsername("johndoe");
        authRequest.setPassword("password123");
    }

    /**
     * Tests a successful login attempt.
     * <p>
     * Verifies that the response contains the expected access token,
     * refresh token, user ID, and that the authentication service
     * was called with the correct arguments.
     * </p>
     */
    @Test
    void loginSuccess() {
        AuthToken accessToken = new AuthToken("access-token", "Bearer", 3600);
        AuthToken refreshToken = new AuthToken("refresh-token", "Bearer", 7200);
        AuthInfo authInfo = new AuthInfo();
        authInfo.setId("user1");
        authInfo.setUsername("johndoe");
        authInfo.setAuthorities(Set.of(UserAuthority.AUTHENTICATED));

        AuthenticationResponse response = new AuthenticationResponse();
        response.setStatus(AuthenticationResponse.Status.SUCCESS);
        response.setToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setInfo(authInfo);

        when(authenticationService.authenticate(any())).thenReturn(response);

        ResponseEntity<AuthResponseDto> result = authController.login(authRequest);

        assertNotNull(result.getBody());
        assertEquals("access-token", result.getBody().getAccessToken());
        assertEquals("refresh-token", result.getBody().getRefreshToken());
        assertEquals("user1", result.getBody().getUserId());
        verify(authenticationService).authenticate(any());
    }

    /**
     * Tests refreshing an access token using a valid refresh token.
     * <p>
     * Verifies that the response contains the new access token,
     * refresh token, user ID, and that the authentication service
     * was called with the correct refresh token.
     * </p>
     */
    @Test
    void refreshToken() {
        String refreshTokenString = "refresh-token";

        AuthToken accessToken = new AuthToken("new-access-token", "Bearer", 3600);
        AuthToken refreshToken = new AuthToken("new-refresh-token", "Bearer", 7200);
        AuthInfo authInfo = new AuthInfo();
        authInfo.setId("user1");
        authInfo.setUsername("johndoe");
        authInfo.setAuthorities(Set.of(UserAuthority.AUTHENTICATED));

        AuthenticationResponse response = new AuthenticationResponse();
        response.setStatus(AuthenticationResponse.Status.SUCCESS);
        response.setToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setInfo(authInfo);

        when(authenticationService.refresh(refreshTokenString)).thenReturn(response);

        ResponseEntity<AuthResponseDto> result = authController.refreshToken(refreshTokenString);

        assertNotNull(result.getBody());
        assertEquals("new-access-token", result.getBody().getAccessToken());
        assertEquals("new-refresh-token", result.getBody().getRefreshToken());
        assertEquals("user1", result.getBody().getUserId());
        verify(authenticationService).refresh(refreshTokenString);
    }
}
