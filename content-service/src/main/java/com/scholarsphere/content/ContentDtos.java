package com.scholarsphere.content;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class ContentDtos {
    private ContentDtos() {}
    public record ContentRequest(@NotBlank String title, @NotBlank String author, @NotNull Content.Type type,
                                 String description, @NotBlank String body) {}
    /** Catalog view - never exposes the protected body. */
    public record ContentResponse(Long id, String title, String author, Content.Type type, String description) {
        static ContentResponse from(Content c) { return new ContentResponse(c.id, c.title, c.author, c.type, c.description); }
    }
    public record ContentReadResponse(Long id, String title, String author, String body) {}
    public record UsageEventRequest(String username, Long contentId, String action, Integer page, Long durationSeconds) {}
}
