package com.example.bankcards.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Objects;

/**
 * Wrapper for {@link Jwt} providing convenient access to
 * commonly used claims.
 * <p>
 * Exposes standard and custom claims such as subject identifiers,
 * subject names, and target subject references.
 * </p>
 *
 * <p><b>Supported claims:</b></p>
 * <ul>
 *     <li>{@code sub} – subject identifier (via {@link Jwt#getSubject()})</li>
 *     <li>{@code sub_name} – subject display name</li>
 *     <li>{@code t_sub} – target subject identifier</li>
 *     <li>{@code t_sub_name} – target subject display name</li>
 *     <li>{@code scope} – granted scopes (if present)</li>
 * </ul>
 *
 * @author Serov Daniil
 * @version 1.0
 */
public class JwtMeta {

    /**
     * Claim name for granted scopes.
     */
    static final String CLAIM_SCOPE = "scope";

    /**
     * Claim name for subject display name.
     */
    static final String CLAIM_SUBJECT_NAME = "sub_name";

    /**
     * Claim name for target subject identifier.
     */
    static final String CLAIM_TARGET_SUBJECT = "t_sub";

    /**
     * Claim name for target subject display name.
     */
    static final String CLAIM_TARGET_SUBJECT_NAME = "t_sub_name";

    /**
     * Wrapped JWT instance.
     */
    private final Jwt jwt;

    /**
     * Creates a new {@code JwtMeta}.
     *
     * @param jwt the JWT to wrap (must not be {@code null})
     */
    public JwtMeta(Jwt jwt) {
        Objects.requireNonNull(jwt, "jwt");
        this.jwt = jwt;
    }

    /**
     * Returns the subject identifier.
     *
     * @return the subject claim
     */
    public String getSubject() {
        return jwt.getSubject();
    }

    /**
     * Returns the subject display name.
     *
     * @return the {@code sub_name} claim or {@code null} if not present
     */
    public String getSubjectName() {
        return jwt.getClaim(CLAIM_SUBJECT_NAME);
    }

    /**
     * Returns the target subject identifier.
     *
     * @return the {@code t_sub} claim or {@code null} if not present
     */
    public String getTargetSubject() {
        return jwt.getClaim(CLAIM_TARGET_SUBJECT);
    }

    /**
     * Returns the target subject display name.
     *
     * @return the {@code t_sub_name} claim or {@code null} if not present
     */
    public String getTargetSubjectName() {
        return jwt.getClaim(CLAIM_TARGET_SUBJECT_NAME);
    }
}
