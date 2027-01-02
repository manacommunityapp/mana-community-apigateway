package com.manacommunity.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Programmatic CORS configuration serving as a fallback.
 * Primary CORS settings are configured via application.yml
 * (spring.cloud.gateway.globalcors).
 */
@Configuration
public class CorsConfig {

    @Value("${gateway.cors.allowed-origins:https://app.manacommunity.com,https://admin.manacommunity.com,http://localhost:3000,http://localhost:5173}")
    private String allowedOrigins;

    @Value("${gateway.cors.allowed-origin-patterns:https://*.manacommunityhub.com,https://*.dev.manacommunityhub.com,http://localhost:*,http://127.0.0.1:*}")
    private String allowedOriginPatterns;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        if ("*".equals(allowedOrigins.trim())) {
            // OWASP/Browser rule: Never combine wildcard origin with allowCredentials: true
            corsConfiguration.addAllowedOrigin("*");
            corsConfiguration.setAllowCredentials(false);
        } else {
            List.of(allowedOrigins.split(",")).forEach(origin -> {
                String trimmed = origin.trim();
                if (!trimmed.isEmpty()) {
                    corsConfiguration.addAllowedOrigin(trimmed);
                }
            });
            List.of(allowedOriginPatterns.split(",")).forEach(pattern -> {
                String trimmed = pattern.trim();
                if (!trimmed.isEmpty()) {
                    corsConfiguration.addAllowedOriginPattern(trimmed);
                }
            });
            corsConfiguration.setAllowCredentials(true);
        }

        corsConfiguration.addAllowedMethod("GET");
        corsConfiguration.addAllowedMethod("POST");
        corsConfiguration.addAllowedMethod("PUT");
        corsConfiguration.addAllowedMethod("DELETE");
        corsConfiguration.addAllowedMethod("PATCH");
        corsConfiguration.addAllowedMethod("OPTIONS");
        corsConfiguration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers",
                "X-Community-Id",
                "X-Tenant-Id",
                "X-Organization-Id",
                "X-Tower-Id",
                "X-Flat-Id",
                "X-Correlation-Id",
                "X-Request-Id",
                "Idempotency-Key",
                "X-Idempotency-Key",
                "X-XSRF-TOKEN",
                "X-Mana-Portal",
                "X-Platform",
                "X-App-Version",
                "traceparent",
                "tracestate",
                "baggage"
        ));
        corsConfiguration.setExposedHeaders(List.of(
                "Authorization",
                "Set-Cookie",
                "X-Correlation-Id",
                "X-Request-Id",
                "Idempotency-Key",
                "traceparent"
        ));
        corsConfiguration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);

        return source;
    }

    @Bean
    public CorsWebFilter corsWebFilter(CorsConfigurationSource corsConfigurationSource) {
        return new CorsWebFilter(corsConfigurationSource);
    }
}
