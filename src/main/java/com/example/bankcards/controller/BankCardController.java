package com.example.bankcards.controller;

import com.example.bankcards.dto.BankCardDto;
import com.example.bankcards.dto.CardCreateRequestDto;
import com.example.bankcards.dto.CardSearchRequestDto;
import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.service.BankCardService;
import com.example.bankcards.service.CurrentUserService;
import com.example.bankcards.service.UserAccountService;
import com.example.bankcards.service.criteria.BankCardCriteria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * REST controller for managing bank cards.
 * <p>
 * Provides endpoints to retrieve, create, update, block, activate, and transfer funds between bank cards.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@RestController
@RequestMapping("/bank-cards")
@RequiredArgsConstructor
@Tag(name = "BankCard", description = "API for bank card operations")
public class BankCardController {

    private final BankCardService bankCardService;
    private final UserAccountService userAccountService;
    private final CurrentUserService currentUserService;

    /**
     * Retrieves the list of bank cards for the current user with pagination.
     *
     * @param request the card search request with pagination parameters
     * @return a page of {@link BankCardDto} objects
     */
    @Operation(summary = "Get user's bank cards with pagination")
    @GetMapping("/")
    public ResponseEntity<Page<BankCardDto>> getUserCards(CardSearchRequestDto request) {
        BankCardCriteria criteria = convert(request);

        Page<BankCardDto> cards = bankCardService.findAll(criteria, PageRequest.of(request.getPage(), request.getSize()))
                .map(BankCardDto::fromEntity);

        return ResponseEntity.ok(cards);
    }

    /**
     * Returns the current balance of a specific bank card.
     *
     * @param cardId the unique ID of the bank card
     * @return the card balance as {@link BigDecimal}
     */
    @Operation(summary = "Get current balance")
    @GetMapping("/balance/{cardId}")
    public ResponseEntity<BigDecimal> getCardBalance(@PathVariable String cardId) {
        return ResponseEntity.ok(bankCardService.getBalance(cardId));
    }

    /**
     * Creates a new bank card for a specific user.
     *
     * @param request the card creation request containing owner ID, initial balance, and validity
     * @return empty response with HTTP 200 status
     */
    @Operation(summary = "Create a new bank card")
    @PostMapping("/")
    public ResponseEntity<Void> createCard(@Valid @RequestBody CardCreateRequestDto request) {
        UserAccount owner = userAccountService.getById(request.getUserId());

        bankCardService.create(owner, request.getValidityMonths(), request.getInitialBalance());

        return ResponseEntity.ok().build();
    }

    /**
     * Blocks a specific bank card.
     *
     * @param cardId the unique ID of the bank card to block
     * @return empty response with HTTP 200 status
     */
    @Operation(summary = "Block a bank card")
    @PutMapping("/block/{cardId}")
    public ResponseEntity<Void> blockCard(@PathVariable String cardId) {
        bankCardService.changeStatus(cardId, BankCard.Status.BLOCKED);

        return ResponseEntity.ok().build();
    }

    /**
     * Activates a specific bank card.
     *
     * @param cardId the unique ID of the bank card to activate
     * @return empty response with HTTP 200 status
     */
    @Operation(summary = "Activate a bank card")
    @PutMapping("/activate/{cardId}")
    public ResponseEntity<Void> activateCard(@PathVariable String cardId) {
        bankCardService.changeStatus(cardId, BankCard.Status.ACTIVE);

        return ResponseEntity.ok().build();
    }

    /**
     * Requests a block for a specific bank card.
     *
     * @param cardId the unique ID of the bank card to request block
     * @return empty response with HTTP 200 status
     */
    @Operation(summary = "Request card block")
    @PutMapping("/request-block/{cardId}")
    public ResponseEntity<Void> requestCardBlock(@PathVariable String cardId) {
        bankCardService.requestCardBlock(cardId);

        return ResponseEntity.ok().build();
    }

    /**
     * Deletes a specific bank card.
     *
     * @param cardId the unique ID of the bank card to delete
     * @return empty response with HTTP 200 status
     */
    @Operation(summary = "Delete a bank card")
    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(@PathVariable String cardId) {
        bankCardService.delete(cardId);

        return ResponseEntity.ok().build();
    }

    /**
     * Transfers funds between the user's own bank cards.
     *
     * @param request the transfer request containing source card ID, target card ID, and amount
     * @return empty response with HTTP 200 status
     */
    @Operation(summary = "Transfer between user's own cards")
    @PostMapping("/transfer")
    public ResponseEntity<Void> transferBetweenCards(@Valid@RequestBody TransferRequestDto request) {
        bankCardService.transferBetweenMyCards(request.getFromCardId(), request.getToCardId(), request.getAmount());

        return ResponseEntity.ok().build();
    }

    /**
     * Converts {@link CardSearchRequestDto} to {@link BankCardCriteria}.
     *
     * @param request the card search request DTO
     * @return the corresponding {@link BankCardCriteria} object
     */
    private BankCardCriteria convert(CardSearchRequestDto request) {
        BankCardCriteria criteria = new BankCardCriteria();

        criteria.setNumber(request.getCardNumber());
        criteria.setStatus(request.getStatus());

        UserAccount currentUser = currentUserService.getUserAccount();
        if (currentUser.isCustomer()) {
            criteria.setOwner(currentUser);
        } else {
            UserAccount filterByCustomer = request.getOwnerId() != null
                    ? userAccountService.getById(request.getOwnerId())
                    : null;

            criteria.setOwner(filterByCustomer);
        }

        return criteria;
    }

}
