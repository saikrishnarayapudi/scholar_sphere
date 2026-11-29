package com.scholarsphere.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

/** Generates and validates HS256 JWTs. Shared by auth-service, gateway and resource services. */
public class JwtUtil {
    private final SecretKey key;
    private final long expirationMs;

    public JwtUtil(String secret, long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generate(String username, List<String> roles) {
        Date now = new Date();
        return Jwts.builder().subject(username).claim("roles", roles)
                .issuedAt(now).expiration(new Date(now.getTime() + expirationMs))
                .signWith(key).compact();
    }

    /** @throws io.jsonwebtoken.ExpiredJwtException if expired; io.jsonwebtoken.JwtException if invalid. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    @SuppressWarnings("unchecked")
    public List<String> roles(Claims claims) {
        List<String> roles = claims.get("roles", List.class);
        return roles == null ? List.of() : roles;
    }

    public long getExpirationMs() { return expirationMs; }
}
