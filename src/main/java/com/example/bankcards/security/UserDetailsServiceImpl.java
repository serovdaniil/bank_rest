package com.example.bankcards.security;

import com.example.bankcards.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Default implementation of {@link UserDetailsService}.
 * <p>
 * Responsible for loading {@link UserDetails} by username during the
 * authentication process. Delegates lookup to {@link UserAccountRepository}
 * and adapts the result into {@link UserDetailsAdapter}.
 * </p>
 *
 * <p>
 * Throws {@link UsernameNotFoundException} if a user with the given username
 * cannot be found in the system.
 * </p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserAccountRepository userAccountRepository;

    /**
     * Loads user details by the provided username.
     *
     * @param username the username identifying the user whose data is required
     * @return a fully populated {@link UserDetails} (never {@code null})
     * @throws UsernameNotFoundException if the user cannot be found
     * @throws NullPointerException      if the username is {@code null}
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Objects.requireNonNull(username, "username");

        return userAccountRepository.findByUsername(username)
                .map(UserDetailsAdapter::new)
                .orElseThrow(() ->
                        new UsernameNotFoundException(String.format("User not found: %s", username))
                );
    }
}
