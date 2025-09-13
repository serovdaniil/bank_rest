package com.example.bankcards.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

import java.time.Instant;

/**
 * Entity class representing a user account in the system.
 * Contains user authentication details, personal information, and account metadata.
 * Extends AbstractDataObject to inherit common entity properties.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Entity
@Getter
@Setter
@Table(name = "user_account")
public class UserAccount extends AbstractDataObject {

    /**
     * Username (login) for authentication.
     * Must be unique across the system and should be treated as case-insensitive.
     */
    @Column(name = "username", nullable = false, unique = true, updatable = false)
    private String username;

    /**
     * Securely encoded user password.
     * Uses Spring Security's delegating password encoder for encoding and verification.
     *
     * @see org.springframework.security.crypto.password.PasswordEncoder
     * @see PasswordEncoderFactories#createDelegatingPasswordEncoder()
     */
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * Timestamp indicating when the current password was set.
     * Used for password expiration and security tracking.
     */
    @Column(name = "password_timestamp", nullable = false)
    private Instant passwordTimestamp;

    /**
     * User's role in the system, determining access permissions and authorities.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;

    /**
     * User's email address for communication and notifications.
     */
    @Column(name = "email", nullable = false)
    private String email;

    /**
     * User's phone number for contact purposes.
     */
    @Column(name = "phone", nullable = false)
    private String phone;

    /**
     * User's first name (given name).
     */
    @Column(name = "person_first_name", nullable = false)
    private String firstName;

    /**
     * User's last name (family name).
     */
    @Column(name = "person_last_name", nullable = false)
    private String lastName;

    /**
     * User's patronymic (middle name), optional field.
     */
    @Column(name = "person_middle_name")
    private String middleName;

    /**
     * Flag indicating whether the user account is active and enabled.
     * Inactive accounts cannot authenticate or access the system.
     */
    @Column(name = "active", nullable = false)
    private boolean active;

    /**
     * Timestamp of when the user account was created.
     */
    @Column(name = "create_timestamp", nullable = false)
    private Instant createTimestamp;

    /**
     * Timestamp of the last update to the user account information.
     */
    @Column(name = "update_timestamp")
    private Instant updateTimestamp;

    /**
     * Timestamp of the user's last successful login.
     */
    @Column(name = "login_timestamp")
    private Instant loginTimestamp;

    /**
     * Checks if the user has the CUSTOMER role.
     *
     * @return true if the user has CUSTOMER role, false otherwise
     */
    public boolean isCustomer() {
        return role.equals(UserRole.CUSTOMER);
    }

    /**
     * Verifies if the provided raw password matches the encoded password.
     *
     * @param rawPassword the raw password to verify
     * @return true if the password matches, false otherwise
     */
    public boolean isPasswordMatches(String rawPassword) {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder().matches(rawPassword, password);
    }

    /**
     * Checks if the user has the specified authority based on their role.
     *
     * @param authority the authority to check
     * @return true if the user has the authority, false otherwise
     */
    public boolean hasAuthority(UserAuthority authority) {
        return getRole().getAuthorities().contains(authority);
    }

}