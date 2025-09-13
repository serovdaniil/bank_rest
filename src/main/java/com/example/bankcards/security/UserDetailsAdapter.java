package com.example.bankcards.security;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Adapter that bridges {@link UserAccount} with Spring Security's
 * {@link UserDetails} interface.
 * <p>
 * Wraps user account data into a Spring Security {@link User} object,
 * including credentials, enabled status, and granted authorities.
 * </p>
 *
 * <p>Authorities include:</p>
 * <ul>
 *     <li>A role-based authority in the form {@code ROLE_<ROLE_NAME>}.</li>
 *     <li>Scope-based authorities for each {@link com.example.bankcards.entity.UserAuthority}
 *     in the form {@code SCOPE_<AUTHORITY_NAME>}.</li>
 * </ul>
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Getter
public class UserDetailsAdapter extends User implements UserDetails {

    /**
     * Unique identifier of the user.
     */
    private final String userId;

    /**
     * The wrapped user account entity.
     */
    private final UserAccount account;

    /**
     * Creates a new {@code UserDetailsAdapter}.
     *
     * @param account the user account entity to adapt
     */
    public UserDetailsAdapter(UserAccount account) {
        super(
                account.getUsername(),
                account.getPassword(),
                account.isActive(),
                true,
                true,
                true,
                collectAuthoritiesFromRole(account.getRole())
        );

        this.userId = account.getId();
        this.account = account;
    }

    /**
     * Collects granted authorities based on the user role.
     *
     * @param role the user role
     * @return the granted authorities
     */
    private static Collection<? extends GrantedAuthority> collectAuthoritiesFromRole(UserRole role) {
        List<SimpleGrantedAuthority> result = new ArrayList<>();

        result.add(new SimpleGrantedAuthority("ROLE_" + role.name()));

        result.addAll(role.getAuthorities().stream()
                .map(it -> new SimpleGrantedAuthority("SCOPE_" + it.name()))
                .collect(Collectors.toList())
        );

        return result;
    }
}
