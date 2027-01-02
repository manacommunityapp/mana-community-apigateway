package com.manacommunity.gateway.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Binds public paths configuration with safe defaults for Swagger, Actuator,
 * Fallback endpoints, Route Registry, and public Authentication endpoints.
 */
@Data
@Component
@ConfigurationProperties(prefix = "gateway.security")
public class GatewaySecurityProperties {

    private List<String> publicPaths = new ArrayList<>(List.of(
            "/api/v*/auth/**",
            "/api/auth/**",
            "/api/otp/**",
            "/api/public/**",
            "/api/v*/public/**",
            "/api/education/public/**",
            "/api/v*/education/public/**",
            "/api/communities",
            "/api/communities/lookup",
            "/api/communities/check-unit",
            "/api/communities/public/**",
            "/api/communities/*/blocks",
            "/api/v*/communities/*/blocks",
            "/api/health/providers/**",
            "/api/health/specialties/**",
            "/api/v1/fresh/cities",
            "/api/v1/fresh/service-zones",
            "/api/v1/fresh/serviceability",
            "/api/v1/fresh/products",
            "/api/v1/fresh/products/**",
            "/api/fresh/products/**",
            "/api/v1/fresh-kitchen/**",
            "/api/v1/wellness-basket/plans",
            "/api/wellness-basket/plans",
            "/api/sports/public/**",
            "/api/sports/events/by-uuid/**",
            "/api/analytics/events",
            "/api/v1/analytics/events",
            "/api/frontend-logs",
            "/ws/**",
            "/actuator/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",
            "/webjars/**",
            "/fallback/**",
            "/gateway/health",
            "/gateway/routes/readiness"
    ));

    private java.util.Map<String, List<String>> roleMappings = new java.util.LinkedHashMap<>();
    private java.util.Map<String, List<String>> permissionMappings = new java.util.LinkedHashMap<>();
}