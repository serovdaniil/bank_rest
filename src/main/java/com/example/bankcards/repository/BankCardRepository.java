package com.example.bankcards.repository;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;

/**
 * Repository interface for {@link BankCard} entity operations.
 * Provides methods for accessing and managing bank card data in the database.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Repository
public interface BankCardRepository extends JpaRepositoryImplementation<BankCard, String> {

    /**
     * Blocks all bank cards associated with a specific user account.
     * This method updates the status of all cards belonging to the specified owner to 'BLOCKED'.
     *
     * @param owner the user account whose cards should be blocked
     */
    @Modifying
    @Query("update BankCard bc set bc.status = 'BLOCKED' where bc.owner = :owner")
    void blockUserCards(@Param(value = "owner") UserAccount owner);

    /**
     * Deletes all bank cards associated with a specific user account.
     *
     * @param owner the user account whose cards should be deleted
     */
    void deleteByOwner(UserAccount owner);
}