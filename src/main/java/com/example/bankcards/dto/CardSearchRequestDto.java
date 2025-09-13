package com.example.bankcards.dto;

import com.example.bankcards.entity.BankCard;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Data Transfer Object for card search requests with pagination support.
 * Contains filtering criteria and pagination parameters for searching bank cards.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "Request for card search with pagination")
public class CardSearchRequestDto {

    /**
     * Page number for pagination (0-based indexing).
     * Defaults to the first page (0) if not specified.
     */
    @Schema(description = "Page number (0-based)", example = "0")
    private Integer page = 0;

    /**
     * Number of items to return per page.
     * Defaults to 10 items per page if not specified.
     */
    @Schema(description = "Number of items per page", example = "10")
    private Integer size = 10;

    /**
     * Partial card number for search (case-insensitive partial matching).
     * Optional filter parameter.
     */
    @Schema(description = "Search by card number (partial match)", example = "1234", nullable = true)
    private String cardNumber;

    /**
     * Filter by specific card status.
     * Optional filter parameter.
     */
    @Schema(description = "Filter by card status", example = "ACTIVE", nullable = true)
    private BankCard.Status status;

    /**
     * Filter by customer/owner ID.
     * Optional filter parameter to find cards belonging to a specific user.
     */
    @Schema(description = "Search by customer ID", example = "e3c60709-dc3e-4f0f-9b72-b8e7ca436f1c", nullable = true)
    private String ownerId;
}