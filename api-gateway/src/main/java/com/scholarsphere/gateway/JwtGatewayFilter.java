package com.scholarsphere.gateway;

import com.scholarsphere.common.security.JwtUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** Edge protection: rejects requests without a valid, unexpired JWT before they reach any service. */
@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {
    private final JwtUtil jwtUtil;

    public JwtGatewayFilter(JwtUtil jwtUtil) { this.jwtUtil = jwtUtil; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (path.startsWith("/auth/") || path.startsWith("/actuator")) return chain.filter(exchange);

        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) return unauthorized(exchange, "Missing bearer token");
        try {
            jwtUtil.parse(header.substring(7));
        } catch (ExpiredJwtException e) {
            return unauthorized(exchange, "Token expired");
        } catch (JwtException | IllegalArgumentException e) {
            return unauthorized(exchange, "Invalid token");
        }
        return chain.filter(exchange);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String json = "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"" + message + "\"}";
        DataBuffer buf = exchange.getResponse().bufferFactory().wrap(
                Objects.requireNonNull(json.getBytes(StandardCharsets.UTF_8)));
        return exchange.getResponse().writeWith(Objects.requireNonNull(Mono.just(buf)));
    }

    @Override
    public int getOrder() { return -100; }
}
