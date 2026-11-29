package com.scholarsphere.usage;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "usage_events")
public class UsageEvent {
    public enum Action { OPEN, PROGRESS, CLOSE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String username;
    @Column(nullable = false)
    public Long contentId;
    @Enumerated(EnumType.STRING)
    public Action action;
    public Integer page;
    public Long durationSeconds;
    public Instant occurredAt;
}
