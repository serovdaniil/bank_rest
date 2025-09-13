package com.example.bankcards.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for setting up OpenAPI (Swagger) documentation.
 * This class defines beans for customizing the OpenAPI documentation
 * and configuring security schemes for JWT authentication.
 *
 * @author Serov Daniil
 * @version 1.0
 */
@Configuration
public class OpenAPIConfig {

    /**
     * Creates and configures a custom OpenAPI specification.
     * Sets up API information, security requirements, and JWT bearer authentication scheme.
     *
     * @return Customized OpenAPI instance with API documentation details
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .openapi("3.0.1")
                .info(new Info()
                        .title("Bank REST API")
                        .version("1.0.0")
                        .description("Bank REST API Documentation"))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                        )
                );
    }

    /**
     * Creates a grouped OpenAPI configuration for public API endpoints.
     * This group includes all endpoints matching the specified path pattern.
     *
     * @return GroupedOpenApi instance configured for public API documentation
     */
    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("public")
                .pathsToMatch("/**")
                .build();
    }

}