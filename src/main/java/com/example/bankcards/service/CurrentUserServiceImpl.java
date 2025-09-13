package com.example.bankcards.service;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.exception.ObjectNotFoundException;
import com.example.bankcards.repository.UserAccountRepository;
import com.example.bankcards.security.JwtMeta;
import com.example.bankcards.security.UserDetailsAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

/**
 * Implementation of {@link CurrentUserService}.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class CurrentUserServiceImpl implements CurrentUserService {

    private final UserAccountRepository repository;

    @Override
    public String getUserId() {
        Authentication authentication = getCurrentAuthentication();

        return extractUserId(authentication);
    }

    @Override
    public UserAccount getUserAccount() {
        String userId = getUserId();

        if (userId == null) {
            return null;
        }

        return repository.findById(getUserId())
                .orElseThrow(() -> new ObjectNotFoundException("Not found user"));
    }

    private Authentication getCurrentAuthentication() {
        Authentication authentication = getCurrentSecurityContext().getAuthentication();

        if (authentication == null) {
            throw new IllegalStateException("Authentication is absent in current context!");
        }

        if (!authentication.isAuthenticated()) {
            throw new IllegalStateException("Authentication is in 'not-authenticated' state in current context!");
        }

        return authentication;
    }

    private String extractUserId(Authentication authentication) {
        Object principal = authentication.getPrincipal();

        if (principal == null) {
            throw new IllegalStateException("Authentication has no expected principal!");
        }

        if (principal instanceof Jwt) {
            JwtMeta jwt = new JwtMeta((Jwt) principal);
            String userId = jwt.getSubject();

            if (userId == null) {
                throw new IllegalStateException("JWT has no expected subject!");
            }

            return userId;
        }

        if (principal instanceof UserDetailsAdapter) {
            String userId = ((UserDetailsAdapter) principal).getUserId();

            if (userId == null) {
                throw new IllegalStateException("UserDetails has no expected userId!");
            }

            return userId;
        }

        throw new IllegalStateException("Could not extract userId from authentication object of type " + principal.getClass());
    }

    private SecurityContext getCurrentSecurityContext() {
        return SecurityContextHolder.getContext();
    }
}
