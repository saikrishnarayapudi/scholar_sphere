package com.scholarsphere.content;

import com.scholarsphere.content.ContentDtos.UsageEventRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/** Content -> Usage: load-balanced via Eureka service name. */
@FeignClient(name = "usage-service")
public interface UsageClient {
    @PostMapping("/internal/usage/events")
    void record(@RequestBody UsageEventRequest event);
}
