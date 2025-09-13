package com.example.bankcards.entity;

/**
 * Enumeration representing user authorities (permissions) in the system.
 * Authorities define specific permissions and access rights that can be
 * granted to users based on their roles.
 *
 * @author Serov Daniil
 * @version 1.0
 */
public enum UserAuthority {

    /**
     * Basic authentication authority indicating the user is authenticated.
     * This is typically granted to all logged-in users.
     */
    AUTHENTICATED,

    /**
     * Authority allowing access to customer-specific functions and features.
     * Granted to users with customer role for standard banking operations.
     */
    CUSTOMER,

    /**
     * Authority allowing access to administrative functions and system management.
     * Granted to users with administrator role for system administration tasks.
     */
    ADMINISTRATIVE

}