package com.scholarsphere.content;

import com.scholarsphere.common.error.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {
    @Mock ContentRepository repo;
    @Mock UsageClient usage;

    Content sample() {
        Content c = new Content();
        c.id = 1L; c.title = "T"; c.author = "A"; c.type = Content.Type.BOOK; c.body = "secret body";
        return c;
    }

    @Test
    void readReturnsBodyAndRecordsUsage() {
        when(repo.findById(1L)).thenReturn(Optional.of(sample()));
        var result = new ContentService(repo, usage).read(1L, "alice");
        assertThat(result.body()).isEqualTo("secret body");
        verify(usage).record(argThat(e -> e.username().equals("alice") && e.contentId() == 1L && e.action().equals("OPEN")));
    }

    @Test
    void readStillSucceedsWhenUsageServiceIsDown() {
        when(repo.findById(1L)).thenReturn(Optional.of(sample()));
        doThrow(new RuntimeException("usage down")).when(usage).record(any());
        assertThat(new ContentService(repo, usage).read(1L, "alice").title()).isEqualTo("T");
    }

    @Test
    void missingContentThrowsNotFound() {
        when(repo.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> new ContentService(repo, usage).get(9L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void catalogViewDoesNotLeakBody() {
        when(repo.findAll()).thenReturn(java.util.List.of(sample()));
        assertThat(new ContentService(repo, usage).list().get(0).toString()).doesNotContain("secret body");
    }
}
