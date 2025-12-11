package com.employeeservice.mcp.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Keycloak Authentication Configuration
 * Obtains and manages service account tokens with "director" role
 */
@Configuration
public class KeycloakAuthConfig {

    private static final Logger logger = LoggerFactory.getLogger(KeycloakAuthConfig.class);

    @Value("${keycloak.token-uri}")
    private String tokenUri;

    @Value("${keycloak.client-id}")
    private String clientId;

    @Value("${keycloak.client-secret}")
    private String clientSecret;

    private String accessToken;
    private long tokenExpiresAt;

    private final WebClient webClient = WebClient.builder().build();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    /**
     * Initialize and obtain first token on startup
     */
    @PostConstruct
    public void init() {
        logger.info("Initializing Keycloak authentication...");
        try {
            obtainAccessToken();
            logger.info("Keycloak authentication initialized successfully");
        } catch (Exception e) {
            logger.warn("Could not connect to Keycloak at startup. Will retry when tools are invoked. Error: {}",
                    e.getMessage());
        }

        // Schedule token refresh every 4 minutes (tokens typically last 5 minutes)
        scheduler.scheduleAtFixedRate(this::refreshTokenIfNeeded, 4, 4, TimeUnit.MINUTES);
    }

    /**
     * Get current access token
     */
    public String getAccessToken() {
        if (accessToken == null || System.currentTimeMillis() >= tokenExpiresAt) {
            obtainAccessToken();
        }
        return accessToken;
    }

    /**
     * Obtain access token from Keycloak using client credentials flow
     */
    private synchronized void obtainAccessToken() {
        try {
            logger.debug("Requesting access token from Keycloak: {}", tokenUri);

            MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
            formData.add("grant_type", "client_credentials");
            formData.add("client_id", clientId);
            formData.add("client_secret", clientSecret);

            Map<String, Object> response = webClient.post()
                    .uri(tokenUri)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formData))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.containsKey("access_token")) {
                accessToken = (String) response.get("access_token");

                // Calculate expiration time (expires_in is in seconds)
                int expiresIn = (int) response.get("expires_in");
                tokenExpiresAt = System.currentTimeMillis() + (expiresIn * 1000L) - 30000; // 30s buffer

                logger.info("Access token obtained successfully. Expires in {} seconds", expiresIn);
            } else {
                logger.error("Failed to obtain access token: Invalid response from Keycloak");
            }

        } catch (Exception e) {
            logger.error("Error obtaining access token from Keycloak", e);
            throw new RuntimeException("Failed to authenticate with Keycloak", e);
        }
    }

    /**
     * Refresh token if it's about to expire
     */
    private void refreshTokenIfNeeded() {
        if (System.currentTimeMillis() >= tokenExpiresAt - 60000) { // Refresh 1 min before expiry
            logger.debug("Token is about to expire, refreshing...");
            obtainAccessToken();
        }
    }
}
