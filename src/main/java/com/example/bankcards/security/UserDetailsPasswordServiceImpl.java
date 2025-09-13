package com.example.bankcards.security;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Default implementation of {@link UserDetailsPasswordService}.
 * <p>
 * Provides support for updating user passwords in persistent storage
 * when Spring Security detects that a password encoding upgrade is required.
 * </p>
 *
 * <p>
 * The implementation delegates to {@link UserAccountRepository} for persistence
 * and returns an updated {@link UserDetailsAdapter}.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Service
public class UserDetailsPasswordServiceImpl implements UserDetailsPasswordService {

    @Autowired
    private UserAccountRepository userAccountRepository;

    /**
     * Updates the password for the given user and returns
     * an updated {@link UserDetails} instance.
     *
     * @param user        the user whose password should be updated
     * @param newPassword the new encoded password
     * @return the updated {@link UserDetails} instance
     * @throws UsernameNotFoundException if the user cannot be found
     */
    @Override
    public UserDetails updatePassword(UserDetails user, String newPassword) {
        UserAccount account = userAccountRepository
                .findByUsername(user.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException(
                        String.format("User not found: '%s'", user.getUsername())
                ));

        account.setPassword(newPassword);
        account = userAccountRepository.saveAndFlush(account);

        return new UserDetailsAdapter(account);
    }

}
