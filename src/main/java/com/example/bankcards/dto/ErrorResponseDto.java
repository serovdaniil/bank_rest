package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;

/**
 * Data Transfer Object (DTO) representing error response payload.
 * <p>
 * Provides structured error details for REST API responses,
 * including HTTP status code, error message, timestamp, and optional details.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "Error response")
public class ErrorResponseDto {

    /**
     * HTTP status code.
     */
    @Schema(description = "HTTP status code", example = "400")
    private int status;

    /**
     * Error message.
     */
    @Schema(description = "Error message", example = "Invalid request parameters")
    private String message;

    /**
     * Timestamp when the error occurred.
     */
    @Schema(description = "Timestamp when error occurred", example = "2025-09-13T12:34:56Z")
    private Instant timestamp;

    /**
     * Detailed error description.
     */
    @Schema(description = "Detailed error description", example = "Field 'email' must not be empty")
    private String details;

    /**
     * Creates an error response DTO with the given details.
     *
     * @param status  HTTP status code
     * @param message error message
     * @param details detailed description
     */
    public ErrorResponseDto(int status, String message, String details) {
        this.status = status;
        this.message = message;
        this.details = details;
        this.timestamp = Instant.now();
    }
}
