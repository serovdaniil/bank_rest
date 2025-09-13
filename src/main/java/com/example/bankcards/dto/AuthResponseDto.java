package com.example.bankcards.dto;

import com.example.bankcards.entity.UserAuthority;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.Set;

/**
 * Data Transfer Object for authentication response.
 * Contains tokens and user information returned after successful authentication.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Builder
@Schema(description = "Authentication tokens response")
public class AuthResponseDto {

    /**
     * JWT access token for authenticated requests.
     */
    @Schema(description = "Access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    /**
     * JWT refresh token for obtaining new access tokens.
     */
    @Schema(description = "Refresh token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String refreshToken;

    /**
     * Type of the token, typically "Bearer".
     */
    @Schema(description = "Token type", example = "Bearer")
    private String tokenType = "Bearer";

    /**
     * Expiration time of the access token in seconds.
     */
    @Schema(description = "Access token expiration time")
    private int expiresAt;

    /**
     * Set of authorities granted to the authenticated user.
     */
    @Schema(description = "User authorities")
    private Set<UserAuthority> authorities;

    /**
     * Unique identifier of the authenticated user.
     */
    @Schema(description = "User ID")
    private String userId;

    /**
     * Username of the authenticated user.
     */
    @Schema(description = "Username")
    private String username;
}