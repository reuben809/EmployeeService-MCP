package com.employeeservice.mcp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security Configuration for MCP Server
 * Allows public access to the chat UI and API endpoints
 * while maintaining Keycloak client credentials for backend calls
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for API endpoints
                .csrf(csrf -> csrf.disable())
                // Allow all requests without authentication
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll())
                // Disable form login
                .formLogin(form -> form.disable())
                // Disable HTTP Basic auth
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
