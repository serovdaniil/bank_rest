package com.example.bankcards.controller;

import com.example.bankcards.dto.BankCardDto;
import com.example.bankcards.dto.CardCreateRequestDto;
import com.example.bankcards.dto.CardSearchRequestDto;
import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.service.BankCardService;
import com.example.bankcards.service.CurrentUserService;
import com.example.bankcards.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link BankCardController}.
 * <p>
 * Tests endpoints for bank card operations including creation, retrieval,
 * activation, blocking, deletion, and transfers.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class BankCardControllerTest {

    @Mock
    private BankCardService bankCardService;

    @Mock
    private UserAccountService userAccountService;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private BankCardController bankCardController;

    private UserAccount user;

    @BeforeEach
    void setUp() {
        user = new UserAccount();
        user.setId(UUID.randomUUID().toString());
        user.setRole(UserRole.CUSTOMER);
        lenient().when(currentUserService.getUserAccount()).thenReturn(user);
    }

    /**
     * Tests creating a new bank card for a user.
     */
    @Test
    void testCreateCard() {
        CardCreateRequestDto request = new CardCreateRequestDto();
        request.setUserId(user.getId());
        request.setInitialBalance(BigDecimal.valueOf(1000));
        request.setValidityMonths(36);

        when(userAccountService.getById(user.getId())).thenReturn(user);

        ResponseEntity<Void> response = bankCardController.createCard(request);

        assertEquals(200, response.getStatusCodeValue());
        verify(bankCardService).create(user, 36, BigDecimal.valueOf(1000));
    }

    /**
     * Tests transferring funds between user's own cards.
     */
    @Test
    void testTransferBetweenCards() {
        TransferRequestDto request = new TransferRequestDto();
        request.setFromCardId(UUID.randomUUID().toString());
        request.setToCardId(UUID.randomUUID().toString());
        request.setAmount(BigDecimal.valueOf(500));

        ResponseEntity<Void> response = bankCardController.transferBetweenCards(request);

        assertEquals(200, response.getStatusCodeValue());
        verify(bankCardService).transferBetweenMyCards(request.getFromCardId(), request.getToCardId(), BigDecimal.valueOf(500));
    }

    /**
     * Tests retrieving a paginated list of bank cards for the current user.
     */
    @Test
    void testGetUserCards() {
        BankCard card = new BankCard();
        card.setId(UUID.randomUUID().toString());
        card.setBalance(BigDecimal.valueOf(1000));
        card.setNumber("1234 5678 1234 5678");

        when(bankCardService.findAll(any(), any())).thenReturn(new PageImpl<>(List.of(card)));

        ResponseEntity<Page<BankCardDto>> response = bankCardController.getUserCards(new CardSearchRequestDto());

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getTotalElements());
        verify(bankCardService).findAll(any(), any());
    }

    /**
     * Tests blocking a bank card.
     */
    @Test
    void testBlockCard() {
        String cardId = UUID.randomUUID().toString();
        ResponseEntity<Void> response = bankCardController.blockCard(cardId);

        assertEquals(200, response.getStatusCodeValue());
        verify(bankCardService).changeStatus(cardId, BankCard.Status.BLOCKED);
    }

    /**
     * Tests activating a bank card.
     */
    @Test
    void testActivateCard() {
        String cardId = UUID.randomUUID().toString();
        ResponseEntity<Void> response = bankCardController.activateCard(cardId);

        assertEquals(200, response.getStatusCodeValue());
        verify(bankCardService).changeStatus(cardId, BankCard.Status.ACTIVE);
    }

    /**
     * Tests requesting a card block.
     */
    @Test
    void testRequestCardBlock() {
        String cardId = UUID.randomUUID().toString();
        ResponseEntity<Void> response = bankCardController.requestCardBlock(cardId);

        assertEquals(200, response.getStatusCodeValue());
        verify(bankCardService).requestCardBlock(cardId);
    }

    /**
     * Tests deleting a bank card.
     */
    @Test
    void testDeleteCard() {
        String cardId = UUID.randomUUID().toString();
        ResponseEntity<Void> response = bankCardController.deleteCard(cardId);

        assertEquals(200, response.getStatusCodeValue());
        verify(bankCardService).delete(cardId);
    }

    /**
     * Tests retrieving card balance.
     */
    @Test
    void testGetCardBalance() {
        String cardId = UUID.randomUUID().toString();
        when(bankCardService.getBalance(cardId)).thenReturn(BigDecimal.valueOf(1500));

        ResponseEntity<BigDecimal> response = bankCardController.getCardBalance(cardId);

        assertEquals(BigDecimal.valueOf(1500), response.getBody());
        verify(bankCardService).getBalance(cardId);
    }
}
