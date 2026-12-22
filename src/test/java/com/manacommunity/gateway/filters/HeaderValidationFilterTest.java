package com.manacommunity.gateway.filters;

import com.manacommunity.gateway.constants.HeaderConstants;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class HeaderValidationFilterTest {

    private final HeaderValidationFilter filter = new HeaderValidationFilter();

    @Test
    void filter_stripsReservedIdentityAndInternalHeadersFromExternalRequests() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/auth/login")
                .header("X-Internal-Secret", "spoof")
                .header(HeaderConstants.X_USER_ID, "999")
                .header(HeaderConstants.X_USER_ROLES, "SUPER_ADMIN")
                .header(HeaderConstants.X_USER_PERMISSIONS, "ALL")
                .header(HeaderConstants.X_TENANT_ID, "community_2")
                .header("X-Mana-Portal", "resident")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
        StepVerifier.create(filter.filter(exchange, ex -> {
                    forwarded.set(ex);
                    return Mono.empty();
                }))
                .verifyComplete();

        var headers = forwarded.get().getRequest().getHeaders();
        assertThat(headers.containsKey("X-Internal-Secret")).isFalse();
        assertThat(headers.containsKey(HeaderConstants.X_USER_ID)).isFalse();
        assertThat(headers.containsKey(HeaderConstants.X_USER_ROLES)).isFalse();
        assertThat(headers.containsKey(HeaderConstants.X_USER_PERMISSIONS)).isFalse();
        assertThat(headers.containsKey(HeaderConstants.X_TENANT_ID)).isFalse();
        // X-Mana-Portal is preserved as non-authoritative portal context
        assertThat(headers.getFirst("X-Mana-Portal")).isEqualTo("resident");
    }
}
