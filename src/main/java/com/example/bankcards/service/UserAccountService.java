package com.example.bankcards.service;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.service.criteria.UserAccountCriteria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service for managing {@link UserAccount} entities.
 * <p>
 * Provides methods to search, retrieve, create/update, block, activate, and delete user accounts.
 * </p>
 */
public interface UserAccountService {

    /**
     * Finds user accounts matching the specified criteria with pagination support.
     *
     * @param criteria the criteria to filter user accounts
     * @param pageable pagination information
     * @return a page of {@link UserAccount} matching the criteria
     */
    Page<UserAccount> findAll(@NotNull UserAccountCriteria criteria, Pageable pageable);

    /**
     * Retrieves a user account by its unique identifier.
     *
     * @param id the unique ID of the user account
     * @return the {@link UserAccount} with the specified ID
     * @throws com.example.bankcards.exception.ObjectNotFoundException if no user account is found
     */
    UserAccount getById(@NotBlank String id);

    /**
     * Saves or updates a user account.
     *
     * @param userAccount the {@link UserAccount} entity to save or update
     */
    void save(@NotNull UserAccount userAccount);

    /**
     * Blocks a user account, preventing the user from authenticating or performing actions.
     *
     * @param id the unique ID of the user account to block
     */
    void blockUser(@NotBlank String id);

    /**
     * Activates a previously blocked user account.
     *
     * @param id the unique ID of the user account to activate
     */
    void activateUser(@NotBlank String id);

    /**
     * Deletes a user account by its unique identifier.
     *
     * @param id the unique ID of the user account to delete
     */
    void delete(@NotBlank String id);

}
