package com.example.bankcards.dto;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;

/**
 * Data Transfer Object (DTO) representing a user account.
 * <p>
 * Contains user identifiers, credentials (excluding password), personal and contact information,
 * role, account status, and timestamps for creation, last login, and last update.
 * </p>
 * <p>
 * Use {@link #fromEntity(UserAccount)} to convert a {@link UserAccount} entity to this DTO.
 * </p>
 *
 * @see UserAccount
 * @see UserRole
 * @author Serov Daniil
 * @version 1.0
 */
@Data
@Schema(description = "User account data transfer object")
public class UserDto {

    @Schema(description = "Unique user identifier", example = "1")
    private String id;

    @Schema(description = "User login name", example = "john_doe")
    private String username;

    @Schema(description = "User email address", example = "john@example.com")
    private String email;

    @Schema(description = "User phone number", example = "+79123456789")
    private String phone;

    @Schema(description = "User's first name", example = "John")
    private String firstName;

    @Schema(description = "User's last name", example = "Doe")
    private String lastName;

    @Schema(description = "User's middle name (patronymic)", example = "Smith")
    private String middleName;

    @Schema(description = "User role in the system", example = "USER")
    private UserRole role;

    @Schema(description = "Account activation status", example = "true")
    private Boolean active;

    @Schema(description = "Account creation timestamp")
    private Instant createTimestamp;

    @Schema(description = "Last login timestamp")
    private Instant loginTimestamp;

    @Schema(description = "Last update timestamp")
    private Instant updateTimestamp;

    /**
     * Converts a {@link UserAccount} entity to a {@link UserDto}.
     *
     * @param user the user account entity
     * @return the corresponding {@link UserDto}
     */
    public static UserDto fromEntity(UserAccount user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setMiddleName(user.getMiddleName());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        dto.setCreateTimestamp(user.getCreateTimestamp());
        dto.setLoginTimestamp(user.getLoginTimestamp());
        dto.setUpdateTimestamp(user.getUpdateTimestamp());
        return dto;
    }
}
