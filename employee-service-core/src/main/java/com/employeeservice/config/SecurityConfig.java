package com.employeeservice.config;

import com.employeeservice.security.JwtAuthConverter;
import com.employeeservice.security.OpaAuthorizationFilter;
import com.employeeservice.security.OpaClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final OpaClient opaClient;

    public SecurityConfig(@Lazy OpaClient opaClient) {
        this.opaClient = opaClient;
    }

    // Bean definition for WebClient.Builder to be used by OpaClient
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        // Example: decode JWTs from an issuer URL (e.g. Okta, Auth0, Keycloak)
        return JwtDecoders.fromIssuerLocation("http://localhost:9080/realms/employee-realm");
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return configureSecurity(http);
    }

    private SecurityFilterChain configureSecurity(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/actuator/health",
                                "/public/**",
                                "/v3/api-docs/**",
                                "/api-docs/**",
                                "/api-docs/swagger-config",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/swagger-ui/oauth2-redirect.html"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new JwtAuthConverter()))
                )
                .addFilterAfter(new OpaAuthorizationFilter(opaClient), BearerTokenAuthenticationFilter.class);

        return http.build();
    }
}
