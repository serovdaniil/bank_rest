package com.example.bankcards.service;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.exception.ObjectNotFoundException;
import com.example.bankcards.repository.BankCardRepository;
import com.example.bankcards.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserAccountServiceImpl}.
 *
 * <p>Tests cover basic CRUD operations, including:</p>
 * <ul>
 *     <li>Retrieving users by ID</li>
 *     <li>Creating and updating users</li>
 *     <li>Blocking and activating users</li>
 *     <li>Deleting users</li>
 * </ul>
 *
 * <p>Mockito is used to mock the dependencies {@link BankCardRepository} and
 * {@link UserAccountRepository}.</p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
class UserAccountServiceImplTest {

    @Mock
    private BankCardRepository bankCardRepository;

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private UserAccountServiceImpl userAccountService;

    /**
     * Tests retrieving an existing user by ID.
     * Verifies that the user is returned correctly and repository is called.
     */
    @Test
    void getByIdExistingUser() {
        UserAccount user = new UserAccount();
        user.setId("user1");

        when(userAccountRepository.findById("user1")).thenReturn(Optional.of(user));

        UserAccount result = userAccountService.getById("user1");
        assertEquals("user1", result.getId());
        verify(userAccountRepository).findById("user1");
    }

    /**
     * Tests retrieving a non-existing user by ID.
     * Expects {@link ObjectNotFoundException} to be thrown.
     */
    @Test
    void getByIdNonExistingUser() {
        when(userAccountRepository.findById("user2")).thenReturn(Optional.empty());
        assertThrows(ObjectNotFoundException.class, () -> userAccountService.getById("user2"));
    }

    /**
     * Tests creating a new user.
     * Verifies that {@link UserAccount#setCreateTimestamp(Instant)} is set and repository save is called.
     */
    @Test
    void createUser() {
        UserAccount user = new UserAccount();
        user.setId(null);

        userAccountService.save(user);

        assertNotNull(user.getCreateTimestamp());
        verify(userAccountRepository).save(user);
    }

    /**
     * Tests updating an existing user.
     * Verifies that {@link UserAccount#setUpdateTimestamp(Instant)} is set and repository save is called.
     */
    @Test
    void updateUser() {
        UserAccount user = new UserAccount();
        user.setId("user1");
        user.setCreateTimestamp(Instant.now());

        userAccountService.save(user);

        assertNotNull(user.getUpdateTimestamp());
        verify(userAccountRepository).save(user);
    }

    /**
     * Tests blocking a user.
     * Verifies that the user's active flag is set to false,
     * the user is saved, and associated bank cards are blocked.
     */
    @Test
    void blockUser() {
        UserAccount user = new UserAccount();
        user.setId("user1");
        user.setActive(true);

        when(userAccountRepository.findById("user1")).thenReturn(Optional.of(user));

        userAccountService.blockUser("user1");

        assertFalse(user.isActive());
        verify(userAccountRepository).save(user);
        verify(bankCardRepository).blockUserCards(user);
    }

    /**
     * Tests activating a user.
     * Verifies that the user's active flag is set to true and repository save is called.
     */
    @Test
    void activateUser() {
        UserAccount user = new UserAccount();
        user.setId("user1");
        user.setActive(false);

        when(userAccountRepository.findById("user1")).thenReturn(Optional.of(user));

        userAccountService.activateUser("user1");

        assertTrue(user.isActive());
        verify(userAccountRepository).save(user);
    }

    /**
     * Tests deleting a user.
     * Verifies that bank cards owned by the user are deleted and the user is removed from the repository.
     */
    @Test
    void deleteUser() {
        UserAccount user = new UserAccount();
        user.setId("user1");

        when(userAccountRepository.findById("user1")).thenReturn(Optional.of(user));

        userAccountService.delete("user1");

        verify(bankCardRepository).deleteByOwner(user);
        verify(userAccountRepository).delete(user);
    }

}
