package com.scholarsphere.auth;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(unique = true, nullable = false)
    public String username;
    @Column(nullable = false)
    public String password;
    @ElementCollection(fetch = FetchType.EAGER)
    public Set<String> roles = new HashSet<>();
}
