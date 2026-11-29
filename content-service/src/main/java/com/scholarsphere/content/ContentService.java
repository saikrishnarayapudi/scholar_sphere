package com.scholarsphere.content;

import com.scholarsphere.common.error.ResourceNotFoundException;
import com.scholarsphere.content.ContentDtos.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentService {
    private static final Logger log = LoggerFactory.getLogger(ContentService.class);
    private final ContentRepository repo;
    private final UsageClient usage;

    public ContentService(ContentRepository repo, UsageClient usage) { this.repo = repo; this.usage = usage; }

    public List<ContentResponse> list() { return repo.findAll().stream().map(ContentResponse::from).toList(); }

    public ContentResponse get(Long id) { return ContentResponse.from(find(id)); }

    public ContentResponse create(ContentRequest r) { return ContentResponse.from(repo.save(apply(new Content(), r))); }

    public ContentResponse update(Long id, ContentRequest r) { return ContentResponse.from(repo.save(apply(find(id), r))); }

    public void delete(Long id) { repo.delete(find(id)); }

    /** Returns protected body and records an OPEN event. Usage tracking is fail-soft: readers are never blocked by analytics outages. */
    public ContentReadResponse read(Long id, String username) {
        Content c = find(id);
        try {
            usage.record(new UsageEventRequest(username, id, "OPEN", 1, null));
        } catch (Exception e) {
            log.warn("Usage tracking failed for content {} user {}: {}", id, username, e.getMessage());
        }
        return new ContentReadResponse(c.id, c.title, c.author, c.body);
    }

    private Content find(@NonNull Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Content " + id + " not found"));
    }

    private @NonNull Content apply(Content c, ContentRequest r) {
        c.title = r.title(); c.author = r.author(); c.type = r.type(); c.description = r.description(); c.body = r.body();
        return c;
    }
}
