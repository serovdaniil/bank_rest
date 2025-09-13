package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Data Transfer Object for authentication requests.
 * Contains credentials required for user authentication.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "Authentication request")
public class AuthRequestDto {

    /**
     * Username for authentication.
     * Must not be blank.
     */
    @NotBlank(message = "Username is required")
    @Schema(description = "Username", example = "admin")
    private String username;

    /**
     * Password for authentication.
     * Must not be blank.
     */
    @NotBlank(message = "Password is required")
    @Schema(description = "Password", example = "password123")
    private String password;

}