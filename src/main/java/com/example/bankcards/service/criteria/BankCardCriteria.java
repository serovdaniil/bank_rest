package com.example.bankcards.service.criteria;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import lombok.Data;

/**
 * Criteria object for filtering {@link BankCard} entities.
 * <p>
 * Provides optional fields to filter by card number, status, and owner.
 * Can be used in repository queries or service layer filtering mechanisms.
 * </p>
 *
 * @see BankCard
 * @see UserAccount
 * @author Serov Daniil
 * @version 1.0
 */
@Data
public class BankCardCriteria {

    /**
     * Bank card number (can be partial or full, depending on query implementation).
     */
    private String number;

    /**
     * Status of the bank card.
     */
    private BankCard.Status status;

    /**
     * Owner of the bank card.
     */
    private UserAccount owner;

}
