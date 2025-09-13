package com.example.bankcards.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;

/**
 * Entity class representing a bank card in the system.
 * Contains card details, ownership information, financial data, and status.
 * Extends AbstractDataObject to inherit common entity properties.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Entity
@Getter
@Setter
@Table(name = "bank_card")
public class BankCard extends AbstractDataObject {

    /**
     * Unique card number identifier.
     * This field is immutable once set and must be unique across all cards.
     */
    @Column(name = "number", nullable = false, unique = true, updatable = false)
    private String number;

    /**
     * Owner of the bank card.
     * Maintains a lazy-loaded one-to-one relationship with UserAccount entity.
     * Cascade operations and orphan removal are enabled for this relationship.
     */
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private UserAccount owner;

    /**
     * Expiration date of the card represented as YearMonth.
     * This field is immutable once set and indicates when the card becomes invalid.
     */
    @Column(name = "expiration_card", nullable = false, updatable = false)
    private YearMonth expirationCard;

    /**
     * Current status of the bank card.
     * Determines the operational state of the card (active, blocked, or archived).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    /**
     * Current available balance on the card.
     * Uses BigDecimal for precise monetary calculations.
     */
    @Column(name = "balance", nullable = false)
    private BigDecimal balance;

    /**
     * Flag indicating if a block has been requested for this card.
     * Used to track pending block requests before they are processed.
     */
    @Column(name = "requested_block", nullable = false)
    private boolean requestedBlock;

    /**
     * Timestamp of when the bank card was created.
     */
    @Column(name = "create_timestamp", nullable = false)
    private Instant createTimestamp;

    /**
     * Timestamp of the last transaction performed with this card.
     * Null if no transactions have occurred yet.
     */
    @Column(name = "last_transaction_timestamp")
    private Instant lastTransactionTimestamp;

    /**
     * Checks if the card is currently in ACTIVE status.
     *
     * @return true if the card status is ACTIVE, false otherwise
     */
    public boolean isActive() {
        return status.equals(Status.ACTIVE);
    }

    /**
     * Enumeration representing possible statuses of a bank card.
     */
    public enum Status {

        /**
         * Card is active and can be used for transactions.
         */
        ACTIVE,

        /**
         * Card is blocked and cannot be used for transactions.
         * Typically used for security reasons or at customer request.
         */
        BLOCKED,

        /**
         * Card is archived and no longer operational.
         * Used for expired or permanently deactivated cards.
         */
        ARCHIVED

    }

}