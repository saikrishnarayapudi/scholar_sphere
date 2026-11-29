package com.scholarsphere.gateway;

import com.scholarsphere.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JwtGatewayFilterTest {
    static final String SECRET = "gateway-test-secret-key-at-least-32-bytes-long!!";
    final JwtUtil jwt = new JwtUtil(SECRET, 60_000);
    final JwtGatewayFilter filter = new JwtGatewayFilter(jwt);
    final GatewayFilterChain chain = mock(GatewayFilterChain.class);

    MockServerWebExchange exchange(@NonNull String path, @Nullable String auth) {
        var b = MockServerHttpRequest.get(path);
        if (auth != null) b.header("Authorization", auth);
        return MockServerWebExchange.from(b.build());
    }

    @Test
    void missingTokenIsRejected() {
        var ex = exchange("/api/content", null);
        filter.filter(ex, chain).block();
        assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        verifyNoInteractions(chain);
    }

    @Test
    void validTokenPassesThrough() {
        when(chain.filter(any())).thenReturn(Mono.empty());
        var ex = exchange("/api/content", "Bearer " + jwt.generate("bob", List.of("SUBSCRIBER")));
        filter.filter(ex, chain).block();
        verify(chain).filter(ex);
    }

    @Test
    void expiredTokenIsRejected() {
        var ex = exchange("/api/content", "Bearer " + new JwtUtil(SECRET, -1000).generate("bob", List.of()));
        filter.filter(ex, chain).block();
        assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void authEndpointsArePublic() {
        when(chain.filter(any())).thenReturn(Mono.empty());
        var ex = exchange("/auth/login", null);
        filter.filter(ex, chain).block();
        verify(chain).filter(ex);
    }
}
