package com.example.bankcards;

import com.example.bankcards.entity.UserAuthority;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

public class EndpointApiMeta {

    public static final String API_PATH_PREFIX = "/bank-rest-api";

    public static void configureAuthorization(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry
                .requestMatchers(
                        AntPathRequestMatcher.antMatcher("/swagger-ui/**"),
                        AntPathRequestMatcher.antMatcher("/v3/api-docs/**"),
                        AntPathRequestMatcher.antMatcher("/swagger-resources/**"),
                        AntPathRequestMatcher.antMatcher("/webjars/**"),
                        AntPathRequestMatcher.antMatcher("/configuration/**"),
                        AntPathRequestMatcher.antMatcher("/api-docs/**"),

                        AntPathRequestMatcher.antMatcher("/actuator/health"),
                        AntPathRequestMatcher.antMatcher("/actuator/info"),

                        AntPathRequestMatcher.antMatcher(apiPath("/auth/login/**"))
                ).permitAll()

                .requestMatchers(
                        AntPathRequestMatcher.antMatcher(apiPath("/auth/refresh/**")),
                        AntPathRequestMatcher.antMatcher(HttpMethod.GET, apiPath("/bank-cards/"))
                ).hasAuthority(scope(UserAuthority.AUTHENTICATED))

                .requestMatchers(
                        AntPathRequestMatcher.antMatcher(apiPath("/bank-cards/balance/**")),
                        AntPathRequestMatcher.antMatcher(apiPath("/bank-cards/request-block/**")),
                        AntPathRequestMatcher.antMatcher(apiPath("/bank-cards/transfer"))
                ).hasAuthority(scope(UserAuthority.CUSTOMER))

                .requestMatchers(
                        AntPathRequestMatcher.antMatcher(apiPath("/users")),
                        AntPathRequestMatcher.antMatcher(apiPath("/users/**")),
                        AntPathRequestMatcher.antMatcher(HttpMethod.POST, apiPath("/bank-cards/**")),
                        AntPathRequestMatcher.antMatcher(HttpMethod.DELETE, apiPath("/bank-cards/**")),
                        AntPathRequestMatcher.antMatcher(apiPath("/bank-cards/block/**")),
                        AntPathRequestMatcher.antMatcher(apiPath("/bank-cards/activate/**")),
                        AntPathRequestMatcher.antMatcher(apiPath("/bank-cards/transfer"))
                ).hasAuthority(scope(UserAuthority.ADMINISTRATIVE));
    }

    private static String apiPath(String path) {
        return API_PATH_PREFIX + path;
    }

    private static String scope(UserAuthority authority) {
        return "SCOPE_" + authority.name();
    }

}
