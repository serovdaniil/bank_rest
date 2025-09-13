package com.example.bankcards.dto;

import com.example.bankcards.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Data Transfer Object (DTO) representing a request for user account search with pagination.
 * <p>
 * Supports filtering by last name and user role, and allows specifying
 * page number and page size for paginated results.
 * </p>
 * <p>
 * Default values: {@code page = 0}, {@code size = 10}.
 * </p>
 *
 * @see UserRole
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "Request for user account search with pagination")
public class UserAccountSearchRequestDto {

    /**
     * Page number (0-based).
     */
    @Schema(description = "Page number (0-based)", example = "0")
    private Integer page = 0;

    /**
     * Number of items per page.
     */
    @Schema(description = "Number of items per page", example = "10")
    private Integer size = 10;

    /**
     * Filter by user's last name (optional).
     */
    @Schema(description = "Search by last name", example = "Ivanov", nullable = true)
    private String lastName;

    /**
     * Filter by user role (optional).
     */
    @Schema(description = "Filter by role", example = "CUSTOMER", nullable = true)
    private UserRole role;
}
