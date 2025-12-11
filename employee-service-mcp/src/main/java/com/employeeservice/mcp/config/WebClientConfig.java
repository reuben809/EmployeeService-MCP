package com.employeeservice.mcp.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * WebClient Configuration for making REST calls to Employee Service Core
 */
@Configuration
public class WebClientConfig {

    @Autowired
    private KeycloakAuthConfig keycloakAuthConfig;

    @Value("${employee.service.core.url}")
    private String coreServiceUrl;

    @Value("${webclient.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${webclient.read-timeout:30000}")
    private int readTimeout;

    @Value("${webclient.write-timeout:30000}")
    private int writeTimeout;

    @Bean
    public WebClient employeeServiceWebClient() {
        // Configure HTTP client with timeouts
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeout)
                .responseTimeout(Duration.ofMillis(readTimeout))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(readTimeout, TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(writeTimeout, TimeUnit.MILLISECONDS)));

        return WebClient.builder()
                .baseUrl(coreServiceUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .filter(addAuthenticationHeader())
                .filter(logRequest())
                .filter(logResponse())
                .build();
    }

    /**
     * Add Keycloak access token to every request
     */
    private ExchangeFilterFunction addAuthenticationHeader() {
        return (request, next) -> {
            String token = keycloakAuthConfig.getAccessToken();
            return next.exchange(
                    org.springframework.web.reactive.function.client.ClientRequest
                            .from(request)
                            .header("Authorization", "Bearer " + token)
                            .build());
        };
    }

    /**
     * Log outgoing requests
     */
    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            System.out.println("→ " + request.method() + " " + request.url());
            return Mono.just(request);
        });
    }

    /**
     * Log incoming responses
     */
    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(response -> {
            System.out.println("← " + response.statusCode());
            return Mono.just(response);
        });
    }
}
