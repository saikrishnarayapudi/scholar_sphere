package com.scholarsphere.usage;

import com.scholarsphere.usage.UsageDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UsageController {
    private final UsageService service;
    public UsageController(UsageService service) { this.service = service; }

    /** Called by content-service on every read (not routed through the gateway). */
    @PostMapping("/internal/usage/events")
    @ResponseStatus(HttpStatus.CREATED)
    public void record(@Valid @RequestBody EventRequest r) {
        service.record(r.username(), r.contentId(), r.action(), r.page(), r.durationSeconds());
    }

    @PostMapping("/api/usage/progress")
    @ResponseStatus(HttpStatus.CREATED)
    public void progress(@Valid @RequestBody ProgressRequest r, Authentication auth) {
        service.record(auth.getName(), r.contentId(), UsageEvent.Action.PROGRESS, r.page(), r.durationSeconds());
    }

    @GetMapping("/api/usage/history/me")
    public List<HistoryItem> myHistory(Authentication auth) { return service.history(auth.getName()); }

    @GetMapping("/api/usage/stats/{contentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ContentStats stats(@PathVariable Long contentId) { return service.stats(contentId); }
}
