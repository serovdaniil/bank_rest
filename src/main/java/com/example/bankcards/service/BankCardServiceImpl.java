package com.example.bankcards.service;

import com.example.bankcards.entity.BankCard;
import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.exception.ObjectNotFoundException;
import com.example.bankcards.exception.UnsupportedTransferException;
import com.example.bankcards.repository.BankCardRepository;
import com.example.bankcards.service.criteria.BankCardCriteria;
import com.example.bankcards.support.jpa.JpaPredicates;
import com.example.bankcards.support.transaction.ReadTransactional;
import com.example.bankcards.support.transaction.WriteTransactional;
import com.example.bankcards.util.CardUtils;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;

/**
 * Implementation of {@link BankCardService} for managing {@link BankCard} entities.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Slf4j
@Service
@AllArgsConstructor
@ReadTransactional
public class BankCardServiceImpl implements BankCardService {

    private final BankCardRepository bankCardRepository;
    private final CurrentUserService currentUserService;

    @Override
    public Page<BankCard> findAll(@NotNull BankCardCriteria criteria, Pageable pageable) {
        log.debug("Finding bank cards with criteria: {}", criteria);
        return bankCardRepository.findAll(toSpecification(criteria), pageable);
    }

    @Override
    public BigDecimal getBalance(@NotBlank String id) {
        return getById(id).getBalance();
    }

    @Override
    @WriteTransactional
    public void create(@NotNull UserAccount owner, @NotNull int month, @NotNull BigDecimal balance) {
        BankCard bankCard = new BankCard();

        bankCard.setNumber(CardUtils.generateCardNumber());
        bankCard.setOwner(owner);
        bankCard.setBalance(balance);
        bankCard.setExpirationCard(YearMonth.now().plusMonths(month));
        bankCard.setRequestedBlock(false);
        bankCard.setStatus(BankCard.Status.ACTIVE);
        bankCard.setCreateTimestamp(Instant.now());

        bankCardRepository.save(bankCard);
        log.info("Created new bank card for user {}", owner.getUsername());
    }

    @Override
    @WriteTransactional
    public void transferBetweenMyCards(@NotBlank String fromId, @NotBlank String toId, @NotNull BigDecimal amount) {
        BankCard fromBankCard = getById(fromId);
        BankCard toBankCard = getById(toId);

        log.debug("Transferring {} from card {} to card {}",
                amount, CardUtils.maskCardNumberFormatted(fromBankCard.getNumber()), CardUtils.maskCardNumberFormatted(toBankCard.getNumber())
        );

        if (!fromBankCard.isActive() || !toBankCard.isActive()) {
            log.warn("Attempted transfer with inactive card: from {}, to {}", fromId, toId);
            throw new UnsupportedTransferException("Cannot transfer from " + fromId + " to " + toId);
        }

        if (fromBankCard.getBalance().compareTo(amount) < 0) {
            log.warn("Insufficient balance for transfer: from {} (balance {}), to {}", fromId, fromBankCard.getBalance(), toId);
            throw new UnsupportedTransferException("You are not allowed to transfer from " + fromId + " to " + toId);
        }

        fromBankCard.setBalance(fromBankCard.getBalance().subtract(amount));
        fromBankCard.setLastTransactionTimestamp(Instant.now());
        bankCardRepository.save(fromBankCard);
        log.info("Debited {} from card {}", amount, CardUtils.maskCardNumberFormatted(fromBankCard.getNumber()));

        toBankCard.setBalance(toBankCard.getBalance().add(amount));
        toBankCard.setLastTransactionTimestamp(Instant.now());
        bankCardRepository.save(toBankCard);
        log.info("Credited {} to card {}", amount, CardUtils.maskCardNumberFormatted(toBankCard.getNumber()));
    }

    @Override
    @WriteTransactional
    public void requestCardBlock(@NotBlank String id) {
        BankCard bankCard = getById(id);

        bankCard.setRequestedBlock(true);
        bankCardRepository.save(bankCard);

        log.info("Requested block for card {}", id);
    }

    @Override
    @WriteTransactional
    public void changeStatus(@NotBlank String id, @NotNull BankCard.Status status) {
        BankCard bankCard = getById(id);

        BankCard.Status oldStatus = bankCard.getStatus();
        bankCard.setStatus(status);
        bankCardRepository.save(bankCard);

        log.info("Changed status of card {} from {} to {}", id, oldStatus, status);
    }

    @Override
    @WriteTransactional
    public void delete(@NotBlank String id) {
        bankCardRepository.deleteById(id);
    }

    private BankCard getById(@NotBlank String id) {
        BankCard bankCard = bankCardRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("BankCard with id " + id + " not found"));

        if (!isOwnedByCurrentUser(bankCard)) {
            log.warn("Access denied for current user to bank card {}", id);
            throw new AccessDeniedException("You are not allowed to access this bank card");
        }

        return bankCard;
    }

    private boolean isOwnedByCurrentUser(@NotNull BankCard bankCard) {
        UserAccount currentUser = currentUserService.getUserAccount();

        if (currentUser.getRole().equals(UserRole.ADMIN)) {
            return true;
        }
        return currentUser.getRole().equals(UserRole.CUSTOMER) && bankCard.getOwner().equals(currentUser);
    }

    private Specification<BankCard> toSpecification(@NotNull BankCardCriteria criteria) {
        return (root, query, cb) -> {
            Predicate result = cb.conjunction();

            String cardNumber = criteria.getNumber();
            if (cardNumber != null) {
                result = cb.and(result,
                        JpaPredicates.containsAllWords(cb, cardNumber, root.get("number"))
                );
            }

            BankCard.Status status = criteria.getStatus();
            if (status != null) {
                result = cb.and(result, cb.equal(root.get("status"), status));
            }

            UserAccount owner = criteria.getOwner();
            if (owner != null) {
                result = cb.and(result, cb.equal(root.get("owner"), owner));
            }

            return result;
        };
    }
}
