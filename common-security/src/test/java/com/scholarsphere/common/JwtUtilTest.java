package com.scholarsphere.common;

import com.scholarsphere.common.security.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {
    static final String SECRET = "unit-test-secret-key-that-is-at-least-32-bytes-long";

    @Test
    void generatesAndParsesToken() {
        JwtUtil util = new JwtUtil(SECRET, 60_000);
        Claims claims = util.parse(util.generate("alice", List.of("SUBSCRIBER")));
        assertThat(claims.getSubject()).isEqualTo("alice");
        assertThat(util.roles(claims)).containsExactly("SUBSCRIBER");
    }

    @Test
    void rejectsExpiredToken() {
        JwtUtil util = new JwtUtil(SECRET, -1000);
        String token = util.generate("alice", List.of("ADMIN"));
        assertThatThrownBy(() -> util.parse(token)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void rejectsTokenSignedWithOtherKey() {
        String token = new JwtUtil("another-secret-key-that-is-also-32-bytes-long!!", 60_000).generate("eve", List.of("ADMIN"));
        assertThatThrownBy(() -> new JwtUtil(SECRET, 60_000).parse(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsGarbage() {
        assertThatThrownBy(() -> new JwtUtil(SECRET, 60_000).parse("not.a.jwt")).isInstanceOf(JwtException.class);
    }
}
