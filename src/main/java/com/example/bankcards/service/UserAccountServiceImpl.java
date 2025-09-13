package com.example.bankcards.service;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.exception.ObjectNotFoundException;
import com.example.bankcards.repository.BankCardRepository;
import com.example.bankcards.repository.UserAccountRepository;
import com.example.bankcards.service.criteria.UserAccountCriteria;
import com.example.bankcards.support.jpa.JpaPredicates;
import com.example.bankcards.support.transaction.ReadTransactional;
import com.example.bankcards.support.transaction.WriteTransactional;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Implementation of {@link UserAccountService} for managing {@link UserAccount} entities.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Slf4j
@Service
@ReadTransactional
@RequiredArgsConstructor
public class UserAccountServiceImpl implements UserAccountService {

    private final BankCardRepository bankCardRepository;
    private final UserAccountRepository userAccountRepository;

    @Override
    public Page<UserAccount> findAll(@NotNull UserAccountCriteria criteria, Pageable pageable) {
        return userAccountRepository.findAll(toSpecification(criteria), pageable);
    }

    @Override
    public UserAccount getById(@NotBlank String id) {
        return userAccountRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("UserAccount with id " + id + " not found"));
    }

    @Override
    @WriteTransactional
    public void save(@NotNull UserAccount userAccount) {
        if (userAccount.getId() == null) {
            userAccount.setCreateTimestamp(Instant.now());
        } else {
            userAccount.setUpdateTimestamp(Instant.now());
        }

        userAccountRepository.save(userAccount);
    }

    @Override
    @WriteTransactional
    public void blockUser(@NotBlank String id) {
        UserAccount userAccount = getById(id);

        userAccount.setActive(false);

        save(userAccount);

        bankCardRepository.blockUserCards(userAccount);
    }

    @Override
    @WriteTransactional
    public void activateUser(@NotBlank String id) {
        UserAccount userAccount = getById(id);

        userAccount.setActive(true);

        save(userAccount);
    }

    @Override
    @WriteTransactional
    public void delete(@NotBlank String id) {
        UserAccount userAccount = getById(id);
        bankCardRepository.deleteByOwner(userAccount);

        userAccountRepository.delete(userAccount);
    }

    private Specification<UserAccount> toSpecification(@NotNull UserAccountCriteria criteria) {
        return (root, query, cb) -> {
            Predicate result = cb.conjunction();

            String lastName = criteria.getLastName();
            if (lastName != null) {
                result = cb.and(result,
                        JpaPredicates.containsAllWords(cb, lastName, root.get("lastName"))
                );
            }

            UserRole role = criteria.getRole();
            if (role != null) {
                result = cb.and(result, cb.equal(root.get("role"), role));
            }

            return result;
        };
    }
}
