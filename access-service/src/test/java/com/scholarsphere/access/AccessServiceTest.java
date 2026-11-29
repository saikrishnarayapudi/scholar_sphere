package com.scholarsphere.access;

import com.scholarsphere.access.AccessDtos.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccessServiceTest {
    @Mock AccessGrantRepository repo;
    @Mock ContentClient content;
    AccessService service;

    @BeforeEach void setUp() { service = new AccessService(repo, content); }

    AccessGrant grant(Instant expires, boolean revoked) {
        AccessGrant g = new AccessGrant();
        g.username = "alice"; g.contentId = 1L; g.expiresAt = expires; g.revoked = revoked;
        return g;
    }

    @Test
    void activeGrantAllowsAccess() {
        when(repo.findByUsernameAndContentIdAndRevokedFalse("alice", 1L)).thenReturn(List.of(grant(Instant.now().plus(Duration.ofDays(1)), false)));
        assertThat(service.hasAccess("alice", 1L)).isTrue();
    }

    @Test
    void expiredGrantDeniesAccess() {
        when(repo.findByUsernameAndContentIdAndRevokedFalse("alice", 1L)).thenReturn(List.of(grant(Instant.now().minusSeconds(60), false)));
        assertThat(service.hasAccess("alice", 1L)).isFalse();
    }

    @Test
    void noGrantDeniesRead() {
        when(repo.findByUsernameAndContentIdAndRevokedFalse("bob", 1L)).thenReturn(List.of());
        assertThatThrownBy(() -> service.read("bob", false, 1L)).isInstanceOf(AccessDeniedException.class);
        verifyNoInteractions(content);
    }

    @Test
    void grantedUserReadsThroughContentService() {
        when(repo.findByUsernameAndContentIdAndRevokedFalse("alice", 1L)).thenReturn(List.of(grant(Instant.now().plus(Duration.ofDays(1)), false)));
        when(content.read(1L)).thenReturn(new ContentReadDto(1L, "T", "A", "body"));
        assertThat(service.read("alice", false, 1L).body()).isEqualTo("body");
    }

    @Test
    void adminBypassesEntitlement() {
        when(content.read(1L)).thenReturn(new ContentReadDto(1L, "T", "A", "body"));
        assertThat(service.read("admin", true, 1L)).isNotNull();
        verifyNoInteractions(repo);
    }

    @Test
    void grantValidatesContentExistsAndDefaultsTo30Days() {
        when(content.getContent(1L)).thenReturn(new ContentDto(1L, "T", "A", "BOOK", "d"));
        when(repo.save(any())).thenAnswer(i -> Objects.requireNonNull(i.getArgument(0)));
        GrantResponse r = service.grant(new GrantRequest("alice", 1L, null));
        assertThat(Duration.between(r.grantedAt(), r.expiresAt()).toDays()).isEqualTo(30);
    }
}
