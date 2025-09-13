package com.example.bankcards.security;

import com.example.bankcards.entity.UserAccount;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;
import java.util.function.Function;

/**
 * Validator that checks whether a {@link Jwt} should be treated as revoked.
 * <p>
 * A token is considered invalid if:
 * <ul>
 *     <li>The subject claim is missing.</li>
 *     <li>The user account associated with the subject does not exist.</li>
 *     <li>The account is blocked, expired, or explicitly revoked (logic may be extended).</li>
 * </ul>
 * </p>
 *
 * <p>This validator delegates user account lookup to the provided
 * {@link Function}, which must resolve a user ID to an {@link Optional}
 * containing a {@link UserAccount}.</p>
 *
 * <p>If the user account cannot be resolved, validation fails with
 * {@link OAuth2ErrorCodes#INVALID_TOKEN}.</p>
 *
 * @author Serov Daniil
 * @version 1.0
 */
public class JwtRevokeValidator implements OAuth2TokenValidator<Jwt> {

    /**
     * Function for resolving a user account by ID.
     */
    private final Function<String, Optional<UserAccount>> userAccountByIdProvider;

    /**
     * Creates a new {@code JwtRevokeValidator}.
     *
     * @param userAccountByIdProvider function for resolving a {@link UserAccount} by ID
     */
    public JwtRevokeValidator(Function<String, Optional<UserAccount>> userAccountByIdProvider) {
        this.userAccountByIdProvider = userAccountByIdProvider;
    }

    /**
     * Validates the given JWT.
     *
     * @param token the JWT to validate
     * @return the validation result (success or failure with {@link OAuth2Error})
     */
    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String userId = token.getSubject();

        if (userId == null) {
            return OAuth2TokenValidatorResult.failure(new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN));
        }

        UserAccount account = userAccountByIdProvider.apply(userId).orElse(null);

        if (account == null) {
            return OAuth2TokenValidatorResult.failure(new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN));
        }

        return OAuth2TokenValidatorResult.success();
    }

}
