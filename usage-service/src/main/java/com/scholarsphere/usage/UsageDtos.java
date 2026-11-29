package com.scholarsphere.usage;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public final class UsageDtos {
    private UsageDtos() {}
    public record EventRequest(@NotBlank String username, @NotNull Long contentId, @NotNull UsageEvent.Action action,
                               Integer page, Long durationSeconds) {}
    public record ProgressRequest(@NotNull Long contentId, @NotNull @Min(1) Integer page, @NotNull @Min(0) Long durationSeconds) {}
    public record HistoryItem(Long contentId, UsageEvent.Action action, Integer page, Long durationSeconds, Instant occurredAt) {}
    public record ContentStats(Long contentId, long totalEvents, long uniqueReaders, long totalSecondsRead) {}
}
