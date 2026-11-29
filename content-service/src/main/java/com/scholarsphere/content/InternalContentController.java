package com.scholarsphere.content;

import com.scholarsphere.content.ContentDtos.ContentReadResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Called only by access-service (not routed by the API Gateway). */
@RestController
@RequestMapping("/internal/content")
public class InternalContentController {
    private final ContentService service;
    public InternalContentController(ContentService service) { this.service = service; }

    @GetMapping("/{id}/read")
    public ContentReadResponse read(@PathVariable Long id, Authentication auth) { return service.read(id, auth.getName()); }
}
