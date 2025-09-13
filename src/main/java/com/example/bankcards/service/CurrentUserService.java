package com.example.bankcards.service;

import com.example.bankcards.entity.UserAccount;

/**
 * Service providing information about the currently authenticated user.
 * <p>
 * This service allows retrieving the current user's unique identifier and
 * the associated {@link UserAccount} entity.
 * </p>
 */
public interface CurrentUserService {

    /**
     * Returns the unique identifier of the currently authenticated user.
     *
     * @return the ID of the current user, never {@code null} if a user is authenticated
     */
    String getUserId();

    /**
     * Returns the {@link UserAccount} entity of the currently authenticated user.
     *
     * @return the current user's account, never {@code null} if a user is authenticated
     */
    UserAccount getUserAccount();

}
