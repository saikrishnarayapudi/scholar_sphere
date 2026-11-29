package com.scholarsphere.access;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "access_grants")
public class AccessGrant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String username;
    @Column(nullable = false)
    public Long contentId;
    public Instant grantedAt;
    public Instant expiresAt;
    public boolean revoked;

    public boolean isActive(Instant now) { return !revoked && expiresAt != null && expiresAt.isAfter(now); }
}
