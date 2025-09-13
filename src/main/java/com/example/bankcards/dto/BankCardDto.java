package com.example.bankcards.dto;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.util.CardUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;

/**
 * Data Transfer Object for Bank Card information.
 * Used to transfer bank card data between layers with masked card number and owner information.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "Bank card data transfer object")
public class BankCardDto {

    /**
     * Unique identifier of the bank card.
     */
    @Schema(description = "Unique card identifier", example = "1")
    private String id;

    /**
     * Masked and formatted card number for security purposes.
     */
    @Schema(description = "Card number", example = "1234567812345678")
    private String number;

    /**
     * Current available balance on the card.
     */
    @Schema(description = "Current card balance", example = "1000.00")
    private BigDecimal balance;

    /**
     * Operational status of the card.
     */
    @Schema(description = "Card status", example = "ACTIVE")
    private BankCard.Status status;

    /**
     * Expiration date of the card in YearMonth format.
     */
    @Schema(description = "Card expiration date in YYYY-MM format", example = "2025-12")
    private YearMonth expirationCard;

    /**
     * Unique identifier of the card owner.
     */
    @Schema(description = "ID of the card owner", example = "1")
    private String ownerId;

    /**
     * Full name of the card owner (first name + last name).
     */
    @Schema(description = "Full name of the card owner", example = "John Doe")
    private String ownerName;

    /**
     * Flag indicating if a block has been requested for this card.
     */
    @Schema(description = "Requested block status", example = "false")
    private boolean requestedBlock;

    /**
     * Timestamp when the card was created.
     */
    @Schema(description = "Card creation timestamp")
    private Instant createTimestamp;

    /**
     * Timestamp of the last transaction performed with this card.
     */
    @Schema(description = "Timestamp of the last transaction")
    private Instant lastTransactionTimestamp;

    /**
     * Converts a BankCard entity to a BankCardDto with masked card number.
     * Extracts owner information and formats the card number for security.
     *
     * @param card the BankCard entity to convert
     * @return BankCardDto with masked card number and owner details
     */
    public static BankCardDto fromEntity(BankCard card) {
        BankCardDto dto = new BankCardDto();
        dto.setId(card.getId());
        dto.setNumber(CardUtils.maskCardNumberFormatted(card.getNumber()));
        dto.setBalance(card.getBalance());
        dto.setStatus(card.getStatus());
        dto.setExpirationCard(card.getExpirationCard());
        dto.setRequestedBlock(card.isRequestedBlock());
        dto.setCreateTimestamp(card.getCreateTimestamp());
        dto.setLastTransactionTimestamp(card.getLastTransactionTimestamp());

        UserAccount owner = card.getOwner();
        if (owner != null) {
            dto.setOwnerId(owner.getId());
            dto.setOwnerName(owner.getFirstName() + " " + owner.getLastName());
        }

        return dto;
    }
}