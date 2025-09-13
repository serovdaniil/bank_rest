package com.example.bankcards.controller;

import com.example.bankcards.dto.AuthRequestDto;
import com.example.bankcards.dto.AuthResponseDto;
import com.example.bankcards.entity.UserAuthority;
import com.example.bankcards.security.AuthenticationRequest;
import com.example.bankcards.security.AuthenticationResponse;
import com.example.bankcards.security.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

/**
 * REST controller for user authentication and token management.
 * <p>
 * Provides endpoints for login and refresh of access tokens.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "API for authentication and access management")
public class AuthController {

    private final AuthenticationService authenticationService;

    /**
     * Authenticates a user and returns access and refresh tokens.
     *
     * @param authRequestDto the authentication request containing username and password
     * @return a response containing access token, refresh token, token type, expiration time, and user info
     */
    @Operation(summary = "User login", description = "Authenticate user and obtain tokens")
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody AuthRequestDto authRequestDto) {
        AuthenticationRequest request = new AuthenticationRequest(
                authRequestDto.getUsername(),
                authRequestDto.getPassword(),
                Set.of(UserAuthority.AUTHENTICATED)
        );
        AuthenticationResponse response = authenticationService.authenticate(request);
        return ResponseEntity.ok(AuthResponseDto.builder()
                .accessToken(response.getToken().token())
                .refreshToken(response.getRefreshToken().token())
                .tokenType(response.getToken().type())
                .expiresAt(response.getToken().expiresIn())
                .userId(response.getInfo().getId())
                .username(response.getInfo().getUsername())
                .authorities(response.getInfo().getAuthorities())
                .build()
        );
    }

    /**
     * Refreshes an access token using a refresh token.
     *
     * @param refreshToken the refresh token to obtain a new access token
     * @return a response containing new access token, refresh token, token type, expiration time, and user info
     */
    @Operation(summary = "Refresh access token", description = "Refresh access token using refresh token")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refreshToken(@RequestBody String refreshToken) {
        AuthenticationResponse response = authenticationService.refresh(refreshToken);
        return ResponseEntity.ok(AuthResponseDto.builder()
                .accessToken(response.getToken().token())
                .refreshToken(response.getRefreshToken().token())
                .tokenType(response.getToken().type())
                .expiresAt(response.getToken().expiresIn())
                .userId(response.getInfo().getId())
                .username(response.getInfo().getUsername())
                .authorities(response.getInfo().getAuthorities())
                .build()
        );
    }

}
