package com.example.bankcards.dto;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;

/**
 * Data Transfer Object (DTO) for creating a new user account.
 * <p>
 * Contains all necessary fields for user registration, including login,
 * password, personal data, contact information, and role.
 * </p>
 * <p>
 * Provides {@link #update(UserAccount)} method to apply DTO data to a
 * {@link UserAccount} entity. Password is only set during creation.
 * </p>
 *
 * <p><b>Note:</b> In production, consider using a secure password handling mechanism,
 * e.g., password generation and notification to the user.</p>
 *
 * @author Serov Daniil
 * @version 1.0
 * @see UserAccount
 * @see UserRole
 */
@Data
@Schema(description = "User account data transfer object")
public class UserCreateEditableDto {

    @Schema(description = "User login name", example = "john_doe", nullable = true)
    private String username;

    @Schema(description = "User password", example = "QeasvAeqf", nullable = true)
    private String password; // todo: consider secure password handling

    @Schema(description = "User email address", example = "john@example.com", nullable = true)
    private String email;

    @Schema(description = "User phone number", example = "+79123456789", nullable = true)
    private String phone;

    @Schema(description = "User's first name", example = "John", nullable = true)
    private String firstName;

    @Schema(description = "User's last name", example = "Doe", nullable = true)
    private String lastName;

    @Schema(description = "User's middle name (patronymic)", example = "Smith", nullable = true)
    private String middleName;

    @Schema(description = "User role in the system", example = "CUSTOMER", nullable = true)
    private UserRole role;

    /**
     * Updates the target {@link UserAccount} entity with values from this DTO.
     * <p>
     * Password is only set if the target account is new (id == null). Also sets
     * password timestamp and marks the account as active upon creation.
     * </p>
     *
     * @param target the {@link UserAccount} entity to update
     */
    public void update(UserAccount target) {
        target.setUsername(username);
        target.setEmail(email);
        target.setPhone(phone);
        target.setLastName(lastName);
        target.setFirstName(firstName);
        target.setMiddleName(middleName);
        target.setRole(role);

        // Set password only during creation
        if (target.getId() == null) {
            target.setPassword(password);
            target.setPasswordTimestamp(Instant.now());
            target.setActive(true);
        }
    }
}
