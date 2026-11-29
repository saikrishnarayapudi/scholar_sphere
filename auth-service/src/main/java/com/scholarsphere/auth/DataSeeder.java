package com.scholarsphere.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Demo users: admin/admin123 (ADMIN) and alice/alice123 (SUBSCRIBER). */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public DataSeeder(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    @Override
    public void run(String... args) {
        seed("admin", "admin123", Set.of("ADMIN", "SUBSCRIBER"));
        seed("alice", "alice123", Set.of("SUBSCRIBER"));
    }

    private void seed(String name, String pw, Set<String> roles) {
        if (users.existsByUsername(name)) return;
        User u = new User();
        u.username = name; u.password = encoder.encode(pw); u.roles = roles;
        users.save(u);
    }
}
