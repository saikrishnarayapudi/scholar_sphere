package com.scholarsphere.access;

import com.scholarsphere.access.AccessDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/access")
public class AccessController {
    private final AccessService service;
    public AccessController(AccessService service) { this.service = service; }

    @PostMapping("/grants")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public GrantResponse grant(@Valid @RequestBody GrantRequest r) { return service.grant(r); }

    @DeleteMapping("/grants/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable Long id) { service.revoke(id); }

    @GetMapping("/grants/me")
    public List<GrantResponse> myGrants(Authentication auth) { return service.grantsFor(auth.getName()); }

    @GetMapping("/check/{contentId}")
    public AccessCheck check(@PathVariable Long contentId, Authentication auth) {
        return new AccessCheck(contentId, isAdmin(auth) || service.hasAccess(auth.getName(), contentId));
    }

    /** Streams protected content inline only; no-store + inline disposition discourage caching and downloading. */
    @GetMapping("/read/{contentId}")
    public ResponseEntity<ContentReadDto> read(@PathVariable Long contentId, Authentication auth) {
        ContentReadDto body = service.read(auth.getName(), isAdmin(auth), contentId);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header("X-Content-Type-Options", "nosniff")
                .body(body);
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
