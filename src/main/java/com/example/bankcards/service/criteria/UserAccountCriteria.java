package com.example.bankcards.service.criteria;

import com.example.bankcards.entity.UserAccount;
import com.example.bankcards.entity.UserRole;
import lombok.Data;

/**
 * Criteria object for filtering {@link UserAccount} entities.
 * <p>
 * Provides optional fields to filter by last name and role.
 * Can be used in repository queries or service layer filtering mechanisms.
 * </p>
 *
 * @see UserAccount
 * @see UserRole
 * @author Serov Daniil
 * @version 1.0
 */
@Data
public class UserAccountCriteria {

    /**
     * Filter by user's last name.
     */
    private String lastName;

    /**
     * Filter by user's role.
     */
    private UserRole role;

}
