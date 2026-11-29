package com.scholarsphere.usage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarsphere.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class UsageControllerIT {
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;
    final ObjectMapper om = new ObjectMapper();

    String admin() { return "Bearer " + jwt.generate("admin", List.of("ADMIN")); }
    String user(String n) { return "Bearer " + jwt.generate(n, List.of("SUBSCRIBER")); }

    MockHttpServletResponse call(MockHttpServletRequestBuilder b, String token, String json) throws Exception {
        if (token != null) b.header("Authorization", token);
        if (json != null) b.contentType("application/json").content(json);
        return mvc.perform(Objects.requireNonNull(b)).andReturn().getResponse();
    }

    @Test
    void unauthenticatedIs401() throws Exception {
        assertThat(call(get("/api/usage/history/me"), null, null).getStatus()).isEqualTo(401);
    }

    @Test
    void trackingFlowRecordsHistoryAndStats() throws Exception {
        String ev = "{\"username\":\"reader1\",\"contentId\":77,\"action\":\"OPEN\",\"page\":1}";
        assertThat(call(post("/internal/usage/events"), user("reader1"), ev).getStatus()).isEqualTo(201);
        assertThat(call(post("/api/usage/progress"), user("reader1"), "{\"contentId\":77,\"page\":5,\"durationSeconds\":120}").getStatus()).isEqualTo(201);

        var hist = om.readTree(call(get("/api/usage/history/me"), user("reader1"), null).getContentAsString());
        assertThat(hist).hasSize(2);

        var stats = om.readTree(call(get("/api/usage/stats/77"), admin(), null).getContentAsString());
        assertThat(stats.get("totalEvents").asLong()).isEqualTo(2);
        assertThat(stats.get("uniqueReaders").asLong()).isEqualTo(1);
        assertThat(stats.get("totalSecondsRead").asLong()).isEqualTo(120);
    }

    @Test
    void historyIsScopedToCaller() throws Exception {
        call(post("/api/usage/progress"), user("u-a"), "{\"contentId\":1,\"page\":2,\"durationSeconds\":10}");
        var hist = om.readTree(call(get("/api/usage/history/me"), user("u-b"), null).getContentAsString());
        assertThat(hist).isEmpty();
    }

    @Test
    void statsRequireAdmin() throws Exception {
        assertThat(call(get("/api/usage/stats/1"), user("alice"), null).getStatus()).isEqualTo(403);
    }

    @Test
    void invalidProgressIs400() throws Exception {
        assertThat(call(post("/api/usage/progress"), user("alice"), "{\"contentId\":1,\"page\":0,\"durationSeconds\":-5}").getStatus()).isEqualTo(400);
    }
}
