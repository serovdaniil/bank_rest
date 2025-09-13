package com.example.bankcards.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for defining global security scheme in OpenAPI documentation.
 * This class uses annotations to configure JWT bearer authentication scheme
 * that will be applied to all API endpoints in the documentation.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class SpringDocConfig {

}