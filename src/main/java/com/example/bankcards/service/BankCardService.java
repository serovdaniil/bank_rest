package com.example.bankcards.service;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.service.criteria.BankCardCriteria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

/**
 * Service interface for managing {@link BankCard} entities.
 * <p>
 * Provides methods to create, read, update, delete, and perform operations on bank cards,
 * including transfers between cards, balance inquiries, and status management.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 * @see BankCard
 * @see BankCardCriteria
 * @see UserAccount
 */
public interface BankCardService {

    /**
     * Finds all bank cards matching the given criteria with pagination.
     *
     * @param criteria the filtering criteria
     * @param pageable the pagination information
     * @return a page of {@link BankCard} matching the criteria
     */
    Page<BankCard> findAll(@NotNull BankCardCriteria criteria, Pageable pageable);

    /**
     * Returns the balance of the bank card with the specified ID.
     *
     * @param id the bank card ID
     * @return the current balance
     */
    BigDecimal getBalance(@NotBlank String id);

    /**
     * Creates a new bank card for the specified owner.
     *
     * @param owner   the card owner
     * @param month   expiration month
     * @param balance initial balance
     */
    void create(@NotNull UserAccount owner, @NotNull int month, @NotNull BigDecimal balance);

    /**
     * Transfers funds between the user's own cards.
     *
     * @param fromId ID of the source card
     * @param toId   ID of the target card
     * @param amount amount to transfer
     */
    void transferBetweenMyCards(@NotBlank String fromId, @NotBlank String toId, @NotNull BigDecimal amount);

    /**
     * Requests to block a bank card by its ID.
     *
     * @param id the bank card ID
     */
    void requestCardBlock(@NotBlank String id);

    /**
     * Changes the status of the specified bank card.
     *
     * @param id     the bank card ID
     * @param status new status
     */
    void changeStatus(@NotBlank String id, @NotNull BankCard.Status status);

    /**
     * Deletes the bank card with the specified ID.
     *
     * @param id the bank card ID
     */
    void delete(@NotBlank String id);
}
