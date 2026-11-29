package com.scholarsphere.usage;

import com.scholarsphere.usage.UsageDtos.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class UsageService {
    private final UsageEventRepository repo;
    public UsageService(UsageEventRepository repo) { this.repo = repo; }

    public void record(String username, Long contentId, UsageEvent.Action action, Integer page, Long duration) {
        UsageEvent e = new UsageEvent();
        e.username = username; e.contentId = contentId; e.action = action;
        e.page = page; e.durationSeconds = duration; e.occurredAt = Instant.now();
        repo.save(e);
    }

    public List<HistoryItem> history(String username) {
        return repo.findByUsernameOrderByOccurredAtDesc(username).stream()
                .map(e -> new HistoryItem(e.contentId, e.action, e.page, e.durationSeconds, e.occurredAt)).toList();
    }

    public ContentStats stats(Long contentId) {
        return new ContentStats(contentId, repo.countByContentId(contentId), repo.countUniqueReaders(contentId), repo.totalSeconds(contentId));
    }
}
