package com.example.bankcards.config;

import com.example.bankcards.security.UserDetailsPasswordServiceImpl;
import com.example.bankcards.security.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AccountStatusUserDetailsChecker;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.EnableGlobalAuthentication;
import org.springframework.security.core.userdetails.UserDetailsPasswordService;
import org.springframework.security.core.userdetails.UserDetailsService;

/**
 * Configuration class for setting up authentication components in the Bank Cards application.
 * This class defines beans for authentication provider, user details service, and password service.
 * It enables global authentication configuration for Spring Security.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Configuration
@EnableGlobalAuthentication
public class AuthenticationConfig {

    /**
     * Creates and configures the authentication provider for user credentials.
     * This bean uses DaoAuthenticationProvider with custom user details services
     * and sets up pre/post authentication checks.
     *
     * @return Configured AuthenticationProvider instance for handling user authentication
     */
    @Bean
    public AuthenticationProvider userCredentialsAuthenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService());
        provider.setUserDetailsPasswordService(userDetailsPasswordService());

        provider.setPreAuthenticationChecks((userDetails) -> {
            // Custom pre-authentication checks can be implemented here
        });
        provider.setPostAuthenticationChecks(new AccountStatusUserDetailsChecker());

        return provider;
    }

    /**
     * Creates the UserDetailsService implementation bean.
     * This service is responsible for loading user-specific data during authentication.
     *
     * @return UserDetailsService implementation instance
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsServiceImpl();
    }

    /**
     * Creates the UserDetailsPasswordService implementation bean.
     * This service handles password updates and encoding for user accounts.
     *
     * @return UserDetailsPasswordService implementation instance
     */
    @Bean
    public UserDetailsPasswordService userDetailsPasswordService() {
        return new UserDetailsPasswordServiceImpl();
    }

}