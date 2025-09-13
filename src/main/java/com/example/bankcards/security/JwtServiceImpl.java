package com.example.bankcards.security;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import com.example.bankcards.repository.UserAccountRepository;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.factories.DefaultJWSSignerFactory;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.proc.SingleKeyJWSKeySelector;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.time.Instant;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link JwtService} based on Nimbus JOSE + JWT.
 * <p>
 * Responsibilities include:
 * <ul>
 *     <li>Creating signed JWT tokens for {@link UserAccount} entities.</li>
 *     <li>Decoding and validating JWT tokens with pluggable validators.</li>
 *     <li>Extracting user-related claims (such as username).</li>
 * </ul>
 * </p>
 *
 * <p>Uses symmetric signing (HS512) with a secret key derived
 * from configured password and salt.</p>
 *
 * @see JwtMeta
 * @see JwtRevokeValidator
 * @see JwtTimestampValidator
 * @see UserAccount
 * @see UserRole
 *
 * author Serov Daniil
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService, InitializingBean {

    /**
     * Signing algorithm.
     */
    private static final JWSAlgorithm JWS_ALGORITHM = JWSAlgorithm.HS512;

    /**
     * Claim name for subject username.
     */
    private static final String CLAIM_SUBJECT_NAME = "sub_name";

    /**
     * Password used for key derivation.
     */
    @Value("${jwt.secret.password}")
    private String secretPassword;

    /**
     * Salt used for key derivation.
     */
    @Value("${jwt.secret.salt}")
    private String secretSalt;

    /**
     * Derived secret key for signing and verifying JWTs.
     */
    private SecretKey secretKey;

    private final UserAccountRepository userAccountRepository;

    /**
     * Initializes the service by generating the signing key.
     */
    @Override
    public void afterPropertiesSet() {
        secretKey = generateKey(secretPassword, secretSalt);
    }

    /**
     * Creates a signed JWT for the given user account.
     *
     * @param account the user account
     * @param ttl     the time-to-live in seconds
     * @return the serialized JWT string
     * @throws JwtException if signing fails
     */
    @Override
    public String create(UserAccount account, long ttl) throws JwtException {
        Instant now = Instant.now();

        JWSHeader header = new JWSHeader.Builder(JWS_ALGORITHM)
                .type(JOSEObjectType.JWT)
                .build();

        UserRole role = account.getRole();

        Set<String> scopes = new HashSet<>();
        scopes.add("ROLE_" + role.name());
        scopes.addAll(role.getAuthorities().stream()
                .map(Enum::name)
                .collect(Collectors.toList())
        );

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(account.getId())
                .claim(JwtMeta.CLAIM_SUBJECT_NAME, account.getUsername())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(ttl)))
                .claim(JwtMeta.CLAIM_SCOPE, String.join(" ", scopes))
                .build();

        SignedJWT signed = sign(header, claims);

        return signed.serialize();
    }

    /**
     * Decodes and validates the given JWT.
     * <p>
     * Applies built-in validators:
     * <ul>
     *     <li>{@link JwtTimestampValidator}</li>
     *     <li>{@link JwtRevokeValidator}</li>
     * </ul>
     * </p>
     *
     * @param token the JWT string
     * @return the decoded JWT
     * @throws JwtException if validation fails
     */
    @Override
    public Jwt decode(String token) throws JwtException {
        return decodeAndValidate(token, List.of(
                new JwtTimestampValidator(),
                new JwtRevokeValidator(userAccountRepository::findById)
        ));
    }

    /**
     * Extracts the username claim from the given JWT.
     * <p>Skips timestamp and revoke validation.</p>
     *
     * @param token the JWT string
     * @return the username claim
     * @throws JwtException if decoding fails
     */
    @Override
    public String extractUsername(String token) throws JwtException {
        Jwt jwt = decodeAndValidate(token, List.of());
        return jwt.getClaim(CLAIM_SUBJECT_NAME);
    }

    private Jwt decodeAndValidate(String token, List<OAuth2TokenValidator<Jwt>> validators) {
        DefaultJWTProcessor<SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();
        jwtProcessor.setJWSKeySelector(new SingleKeyJWSKeySelector<>(JWS_ALGORITHM, secretKey));

        NimbusJwtDecoder decoder = new NimbusJwtDecoder(jwtProcessor);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(validators));

        return decoder.decode(token);
    }

    private SignedJWT sign(JWSHeader header, JWTClaimsSet claims) throws JwtException {
        try {
            JWSSigner signer = new DefaultJWSSignerFactory()
                    .createJWSSigner(new OctetSequenceKey.Builder(secretKey).build());

            SignedJWT result = new SignedJWT(header, claims);
            result.sign(signer);
            return result;
        } catch (JOSEException e) {
            throw new JwtException("Failed to sign JWT token", e);
        }
    }

    private static SecretKey generateKey(String secret, String salt) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            return factory.generateSecret(new PBEKeySpec(secret.toCharArray(),
                    salt.getBytes(StandardCharsets.UTF_8), 1024, 512));
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException(e);
        }
    }

}
