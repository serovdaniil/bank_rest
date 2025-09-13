package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Data Transfer Object for creating a new bank card.
 * Contains the necessary information to create a new bank card for a user.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "Request for creating a new bank card")
public class CardCreateRequestDto {

    /**
     * Unique identifier of the user who will own the new card.
     * This field is required and must not be null.
     */
    @NotNull(message = "User ID is required")
    @Schema(description = "ID of the user who will own the card", example = "46aee6d9-f12e-4d17-b32d-6e4756e55f46")
    private String userId;

    /**
     * Initial balance to set on the new card.
     * Defaults to zero if not specified.
     */
    @Schema(description = "Initial balance for the new card", example = "0.00")
    private BigDecimal initialBalance = BigDecimal.ZERO;

    /**
     * Validity period for the new card in months.
     * Defaults to 36 months (3 years) if not specified.
     */
    @Schema(description = "Card validity period in months", example = "36")
    private Integer validityMonths = 36;

}