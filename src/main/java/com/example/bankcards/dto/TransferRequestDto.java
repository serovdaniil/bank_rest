package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Data Transfer Object (DTO) representing a request for funds transfer between cards.
 * <p>
 * Contains identifiers of source and target cards and the transfer amount.
 * </p>
 * <p>
 * Validation rules ensure that all fields are provided and that the amount is positive.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "Request for funds transfer between cards")
public class TransferRequestDto {

    /**
     * Source card ID.
     */
    @NotNull(message = "Source card ID is required")
    @Schema(description = "Source card ID", example = "0e9f2a98-119b-4b44-9d23-51638189ffcc")
    private String fromCardId;

    /**
     * Target card ID.
     */
    @NotNull(message = "Target card ID is required")
    @Schema(description = "Target card ID", example = "1ab6aa2e-bf8b-4405-8856-16ed67b09da4")
    private String toCardId;

    /**
     * Transfer amount.
     */
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Schema(description = "Transfer amount", example = "100.00")
    private BigDecimal amount;
}
