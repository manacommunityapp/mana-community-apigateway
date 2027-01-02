package com.manacommunity.gateway.security;

import com.manacommunity.gateway.authentication.JwtReactiveAuthenticationManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.security.web.server.util.matcher.NegatedServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.OrServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final List<String> TOKEN_COOKIE_NAMES = List.of(
            "mana_access_token", "access_token", "ACCESS_TOKEN", "jwt"
    );

    private final GatewaySecurityProperties securityProperties;
    private final JwtReactiveAuthenticationManager jwtAuthenticationManager;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        List<String> paths = new ArrayList<>(securityProperties.getPublicPaths());
        if (!paths.contains("/gateway/health")) {
            paths.add("/gateway/health");
        }
        if (!paths.contains("/gateway/routes/readiness")) {
            paths.add("/gateway/routes/readiness");
        }
        log.info("Configuring security with {} public paths", paths.size());

        List<ServerWebExchangeMatcher> publicMatchers = new ArrayList<>();
        publicMatchers.add(ServerWebExchangeMatchers.pathMatchers(HttpMethod.OPTIONS, "/**"));
        for (String path : paths) {
            publicMatchers.add(ServerWebExchangeMatchers.pathMatchers(path));
        }
        ServerWebExchangeMatcher publicMatcher = new OrServerWebExchangeMatcher(
                publicMatchers.toArray(new ServerWebExchangeMatcher[0])
        );

        AuthenticationWebFilter jwtFilter = new AuthenticationWebFilter(jwtAuthenticationManager);
        jwtFilter.setRequiresAuthenticationMatcher(new NegatedServerWebExchangeMatcher(publicMatcher));
        jwtFilter.setSecurityContextRepository(NoOpServerSecurityContextRepository.getInstance());
        jwtFilter.setServerAuthenticationConverter(exchange -> {
            String token = null;
            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7).trim();
            } else {
                var cookies = exchange.getRequest().getCookies();
                for (String cookieName : TOKEN_COOKIE_NAMES) {
                    var cookie = cookies.getFirst(cookieName);
                    if (cookie != null && !cookie.getValue().isBlank()) {
                        token = cookie.getValue().trim();
                        break;
                    }
                }
            }
            if (token != null && !token.isEmpty()) {
                return Mono.just(new UsernamePasswordAuthenticationToken(token, token));
            }
            return Mono.empty();
        });

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.mode(org.springframework.security.web.server.header.XFrameOptionsServerHttpHeadersWriter.Mode.DENY))
                        .contentSecurityPolicy(csp -> csp.policyDirectives("default-src 'self'; frame-ancestors 'none'; object-src 'none'; base-uri 'self'"))
                        .hsts(hsts -> hsts.includeSubdomains(true).maxAge(java.time.Duration.ofDays(365)))
                )
                .addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/gateway/health", "/gateway/routes/readiness").permitAll()
                        .pathMatchers("/gateway/routes/**").hasRole("SUPER_ADMIN")
                        .pathMatchers(paths.toArray(new String[0])).permitAll()
                        .anyExchange().authenticated()
                )
                .build();
    }
}