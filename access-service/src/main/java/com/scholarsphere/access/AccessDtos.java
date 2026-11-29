package com.scholarsphere.access;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;

public final class AccessDtos {
    private AccessDtos() {}
    public record GrantRequest(@NotBlank String username, @NotNull Long contentId, @Positive Integer validDays) {}
    public record GrantResponse(Long id, String username, Long contentId, Instant grantedAt, Instant expiresAt, boolean revoked) {
        static GrantResponse from(AccessGrant g) { return new GrantResponse(g.id, g.username, g.contentId, g.grantedAt, g.expiresAt, g.revoked); }
    }
    public record AccessCheck(Long contentId, boolean allowed) {}
    /** Consumer-side view of content-service's catalog contract. */
    public record ContentDto(Long id, String title, String author, String type, String description) {}
    /** Consumer-side view of content-service's read contract. */
    public record ContentReadDto(Long id, String title, String author, String body) {}
}
