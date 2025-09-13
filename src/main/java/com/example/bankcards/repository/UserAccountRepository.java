package com.example.bankcards.repository;

import com.example.bankcards.entity.UserAccount;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

/**
 * Repository interface for {@link UserAccount} entity operations.
 * Provides methods for accessing and managing user account data in the database.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Repository
public interface UserAccountRepository extends JpaRepositoryImplementation<UserAccount, String> {

    /**
     * Finds a user account by username.
     *
     * @param username the username to search for
     * @return an Optional containing the found UserAccount or empty if not found
     */
    Optional<UserAccount> findByUsername(String username);

    /**
     * Finds a user account by ID.
     *
     * @param id the ID of the user account to search for
     * @return an Optional containing the found UserAccount or empty if not found
     */
    Optional<UserAccount> findById(String id);

    /**
     * Updates the login timestamp for a specific user account.
     * This method is modifying query that updates the loginTimestamp field.
     *
     * @param id the ID of the user account to update
     * @param timestamp the new login timestamp to set
     */
    @Modifying
    @Query("update UserAccount u set u.loginTimestamp = :timestamp where u.id = :id")
    void updateLoginTimestamp(@Param(value = "id") String id, @Param(value = "timestamp") Instant timestamp);

}