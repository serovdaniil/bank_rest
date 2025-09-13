package com.example.bankcards.service;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.exception.ObjectNotFoundException;
import com.example.bankcards.exception.UnsupportedTransferException;
import com.example.bankcards.repository.BankCardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link BankCardServiceImpl}.
 *
 * <p>Tests cover CRUD operations for bank cards, including:</p>
 * <ul>
 *     <li>Retrieving bank card by ID</li>
 *     <li>Creating a new bank card</li>
 *     <li>Transferring between cards</li>
 *     <li>Blocking, activating, and deleting cards</li>
 * </ul>
 *
 * <p>Mockito is used to mock {@link BankCardRepository} and {@link CurrentUserService}.</p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
class BankCardServiceImplTest {

    @Mock
    private BankCardRepository bankCardRepository;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private BankCardServiceImpl bankCardService;

    /**
     * Tests that getting an existing bank card returns the correct balance.
     */
    @Test
    void getBalanceExistingCard() {
        String cardId = UUID.randomUUID().toString();

        BankCard card = new BankCard();
        card.setId(cardId);
        card.setBalance(new BigDecimal("1000"));

        UserAccount user = new UserAccount();
        user.setRole(UserRole.CUSTOMER);
        card.setOwner(user);

        when(bankCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(currentUserService.getUserAccount()).thenReturn(user);

        BigDecimal balance = bankCardService.getBalance(cardId);
        assertEquals(new BigDecimal("1000"), balance);
    }

    /**
     * Tests that retrieving a non-existing card throws ObjectNotFoundException.
     */
    @Test
    void getBalanceNonExistingCard() {
        String cardId = UUID.randomUUID().toString();
        when(bankCardRepository.findById(cardId)).thenReturn(Optional.empty());
        assertThrows(ObjectNotFoundException.class, () -> bankCardService.getBalance(cardId));
    }

    /**
     * Tests creation of a new bank card.
     * Verifies that the repository save method is called and owner is correctly set.
     */
    @Test
    void createCard() {
        UserAccount owner = new UserAccount();
        owner.setUsername("john");
        owner.setRole(UserRole.CUSTOMER);

        bankCardService.create(owner, 12, new BigDecimal("500"));

        ArgumentCaptor<BankCard> captor = ArgumentCaptor.forClass(BankCard.class);
        verify(bankCardRepository).save(captor.capture());

        BankCard savedCard = captor.getValue();
        assertEquals(owner, savedCard.getOwner());
        assertEquals(new BigDecimal("500"), savedCard.getBalance());
        assertEquals(BankCard.Status.ACTIVE, savedCard.getStatus());
        assertFalse(savedCard.isRequestedBlock());
        assertNotNull(savedCard.getCreateTimestamp());
        assertNotNull(savedCard.getExpirationCard());
    }

    /**
     * Tests transferring funds between two active cards with sufficient balance.
     */
    @Test
    void transferBetweenMyCardsSuccess() {
        UserAccount user = new UserAccount();
        user.setRole(UserRole.CUSTOMER);

        BankCard fromCard = new BankCard();
        fromCard.setId("from");
        fromCard.setOwner(user);
        fromCard.setBalance(new BigDecimal("1000"));
        fromCard.setStatus(BankCard.Status.ACTIVE);
        fromCard.setNumber("1111 1111 1111 1111");

        BankCard toCard = new BankCard();
        toCard.setId("to");
        toCard.setOwner(user);
        toCard.setBalance(new BigDecimal("500"));
        toCard.setStatus(BankCard.Status.ACTIVE);
        toCard.setNumber("2222 2222 2222 2222");

        when(bankCardRepository.findById("from")).thenReturn(Optional.of(fromCard));
        when(bankCardRepository.findById("to")).thenReturn(Optional.of(toCard));
        when(currentUserService.getUserAccount()).thenReturn(user);

        bankCardService.transferBetweenMyCards("from", "to", new BigDecimal("200"));

        assertEquals(new BigDecimal("800"), fromCard.getBalance());
        assertEquals(new BigDecimal("700"), toCard.getBalance());

        verify(bankCardRepository).save(fromCard);
        verify(bankCardRepository).save(toCard);
    }


    /**
     * Tests transfer fails when either card is inactive.
     */
    @Test
    void transferBetweenMyCardsInactiveCard() {
        UserAccount user = new UserAccount();
        user.setRole(UserRole.CUSTOMER);

        BankCard fromCard = new BankCard();
        fromCard.setId("from");
        fromCard.setOwner(user);
        fromCard.setBalance(new BigDecimal("1000"));
        fromCard.setStatus(BankCard.Status.BLOCKED);
        fromCard.setNumber("1111 1111 1111 1111");

        BankCard toCard = new BankCard();
        toCard.setId("to");
        toCard.setOwner(user);
        toCard.setBalance(new BigDecimal("500"));
        toCard.setStatus(BankCard.Status.ACTIVE);
        toCard.setNumber("2222 2222 2222 2222");

        when(bankCardRepository.findById("from")).thenReturn(Optional.of(fromCard));
        when(bankCardRepository.findById("to")).thenReturn(Optional.of(toCard));
        when(currentUserService.getUserAccount()).thenReturn(user);

        BigDecimal transferAmount = new BigDecimal("200");

        assertThrows(UnsupportedTransferException.class,
                () -> bankCardService.transferBetweenMyCards("from", "to", transferAmount));

    }

    /**
     * Tests transfer fails when insufficient balance.
     */
    @Test
    void transferBetweenMyCardsInsufficientBalance() {
        UserAccount user = new UserAccount();
        user.setRole(UserRole.CUSTOMER);

        BankCard fromCard = new BankCard();
        fromCard.setId("from");
        fromCard.setOwner(user);
        fromCard.setBalance(new BigDecimal("100"));
        fromCard.setStatus(BankCard.Status.ACTIVE);
        fromCard.setNumber("1111 1111 1111 1111");

        BankCard toCard = new BankCard();
        toCard.setId("to");
        toCard.setOwner(user);
        toCard.setBalance(new BigDecimal("500"));
        toCard.setStatus(BankCard.Status.ACTIVE);
        toCard.setNumber("2222 2222 2222 2222");

        when(bankCardRepository.findById("from")).thenReturn(Optional.of(fromCard));
        when(bankCardRepository.findById("to")).thenReturn(Optional.of(toCard));
        when(currentUserService.getUserAccount()).thenReturn(user);

        BigDecimal transferAmount = new BigDecimal("200");

        assertThrows(UnsupportedTransferException.class,
                () -> bankCardService.transferBetweenMyCards("from", "to", transferAmount));

    }


    /**
     * Tests requesting block sets the requestedBlock flag to true.
     */
    @Test
    void requestCardBlock() {
        UserAccount user = new UserAccount();
        user.setRole(UserRole.CUSTOMER);

        String cardId = UUID.randomUUID().toString();
        BankCard card = new BankCard();
        card.setId(cardId);
        card.setOwner(user);

        when(bankCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(currentUserService.getUserAccount()).thenReturn(user);

        bankCardService.requestCardBlock(cardId);

        assertTrue(card.isRequestedBlock());
        verify(bankCardRepository).save(card);
    }

    /**
     * Tests changing card status updates the status field.
     */
    @Test
    void changeStatus() {
        UserAccount user = new UserAccount();
        user.setRole(UserRole.CUSTOMER);

        String cardId = UUID.randomUUID().toString();
        BankCard card = new BankCard();
        card.setId(cardId);
        card.setOwner(user);
        card.setStatus(BankCard.Status.ACTIVE);

        when(bankCardRepository.findById(cardId)).thenReturn(Optional.of(card));
        when(currentUserService.getUserAccount()).thenReturn(user);

        bankCardService.changeStatus(cardId, BankCard.Status.BLOCKED);

        assertEquals(BankCard.Status.BLOCKED, card.getStatus());
        verify(bankCardRepository).save(card);
    }

    /**
     * Tests deleting a card calls the repository delete method.
     */
    @Test
    void deleteCard() {
        String cardId = UUID.randomUUID().toString();
        bankCardService.delete(cardId);
        verify(bankCardRepository).deleteById(cardId);
    }
}
