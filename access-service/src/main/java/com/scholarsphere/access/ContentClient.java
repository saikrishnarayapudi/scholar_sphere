package com.scholarsphere.access;

import com.scholarsphere.access.AccessDtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Access -> Content: resolved through Eureka and client-side load-balanced. */
@FeignClient(name = "content-service")
public interface ContentClient {
    @GetMapping("/api/content/{id}")
    ContentDto getContent(@PathVariable("id") Long id);

    @GetMapping("/internal/content/{id}/read")
    ContentReadDto read(@PathVariable("id") Long id);
}
