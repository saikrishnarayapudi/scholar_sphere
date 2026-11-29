package com.scholarsphere.auth;

import com.scholarsphere.auth.AuthDtos.*;
import com.scholarsphere.common.error.ConflictException;
import com.scholarsphere.common.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtUtil jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    /** Public registration always creates a SUBSCRIBER - roles can never be self-assigned. */
    public void register(RegisterRequest r) {
        if (users.existsByUsername(r.username())) throw new ConflictException("Username already taken");
        User u = new User();
        u.username = r.username();
        u.password = encoder.encode(r.password());
        u.roles = Set.of("SUBSCRIBER");
        users.save(u);
    }

    public TokenResponse login(LoginRequest r) {
        User u = users.findByUsername(r.username()).orElseThrow(() -> new BadCredentialsException("bad credentials"));
        if (!encoder.matches(r.password(), u.password)) throw new BadCredentialsException("bad credentials");
        List<String> roles = u.roles.stream().sorted().toList();
        return new TokenResponse(jwt.generate(u.username, roles), "Bearer", jwt.getExpirationMs(), u.username, roles);
    }
}
