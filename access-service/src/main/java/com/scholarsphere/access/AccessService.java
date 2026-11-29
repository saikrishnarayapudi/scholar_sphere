package com.scholarsphere.access;

import com.scholarsphere.access.AccessDtos.*;
import com.scholarsphere.common.error.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class AccessService {
    private static final int DEFAULT_DAYS = 30;
    private final AccessGrantRepository repo;
    private final ContentClient contentClient;

    public AccessService(AccessGrantRepository repo, ContentClient contentClient) { this.repo = repo; this.contentClient = contentClient; }

    public GrantResponse grant(GrantRequest r) {
        contentClient.getContent(r.contentId());           // verifies content exists (404 / 503 propagate)
        AccessGrant g = new AccessGrant();
        g.username = r.username(); g.contentId = r.contentId();
        g.grantedAt = Instant.now();
        g.expiresAt = g.grantedAt.plus(Duration.ofDays(r.validDays() == null ? DEFAULT_DAYS : r.validDays()));
        return GrantResponse.from(repo.save(g));
    }

    public void revoke(@NonNull Long grantId) {
        AccessGrant g = repo.findById(grantId).orElseThrow(() -> new ResourceNotFoundException("Grant " + grantId + " not found"));
        g.revoked = true;
        repo.save(g);
    }

    public List<GrantResponse> grantsFor(String username) { return repo.findByUsername(username).stream().map(GrantResponse::from).toList(); }

    public boolean hasAccess(String username, Long contentId) {
        Instant now = Instant.now();
        return repo.findByUsernameAndContentIdAndRevokedFalse(username, contentId).stream().anyMatch(g -> g.isActive(now));
    }

    /** Entitlement check, then Access -> Content (-> Usage) call. */
    public ContentReadDto read(String username, boolean admin, Long contentId) {
        if (!admin && !hasAccess(username, contentId)) throw new AccessDeniedException("No active entitlement for content " + contentId);
        return contentClient.read(contentId);
    }
}
