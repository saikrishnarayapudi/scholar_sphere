package com.scholarsphere.content;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarsphere.common.security.JwtUtil;
import com.scholarsphere.content.ContentDtos.UsageEventRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class ContentControllerIT {
    static final String NEW = "{\"title\":\"X\",\"author\":\"Y\",\"type\":\"BOOK\",\"description\":\"d\",\"body\":\"BODY\"}";
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;
    @Value("${jwt.secret}") String secret;
    @MockBean UsageClient usageClient;
    final ObjectMapper om = new ObjectMapper();

    String admin() { return "Bearer " + jwt.generate("admin", List.of("ADMIN")); }
    String user() { return "Bearer " + jwt.generate("alice", List.of("SUBSCRIBER")); }

    MockHttpServletResponse call(MockHttpServletRequestBuilder b, String token) throws Exception {
        if (token != null) b.header("Authorization", token);
        return mvc.perform(Objects.requireNonNull(b)).andReturn().getResponse();
    }

    @Test
    void noTokenIs401() throws Exception {
        assertThat(call(get("/api/content"), null).getStatus()).isEqualTo(401);
    }

    @Test
    void expiredTokenIs401() throws Exception {
        String expired = "Bearer " + new JwtUtil(secret, -1000).generate("alice", List.of("SUBSCRIBER"));
        var res = call(get("/api/content"), expired);
        assertThat(res.getStatus()).isEqualTo(401);
        assertThat(res.getContentAsString()).contains("Token expired");
    }

    @Test
    void subscriberCanBrowseCatalogWithoutBodies() throws Exception {
        var res = call(get("/api/content"), user());
        assertThat(res.getStatus()).isEqualTo(200);
        assertThat(res.getContentAsString()).contains("Distributed Systems Fundamentals").doesNotContain("Chapter 1");
    }

    @Test
    void subscriberCannotCreate() throws Exception {
        assertThat(call(post("/api/content").contentType("application/json").content(NEW), user()).getStatus()).isEqualTo(403);
    }

    @Test
    void adminCreatesAndFetches() throws Exception {
        var created = call(post("/api/content").contentType("application/json").content(NEW), admin());
        assertThat(created.getStatus()).isEqualTo(201);
        long id = om.readTree(created.getContentAsString()).get("id").asLong();
        assertThat(call(get("/api/content/" + id), user()).getStatus()).isEqualTo(200);
    }

    @Test
    void invalidPayloadIs400() throws Exception {
        assertThat(call(post("/api/content").contentType("application/json").content("{\"title\":\"\"}"), admin()).getStatus()).isEqualTo(400);
    }

    @Test
    void internalReadReturnsBodyAndLogsUsage() throws Exception {
        var res = call(get("/internal/content/1/read"), user());
        assertThat(res.getStatus()).isEqualTo(200);
        assertThat(res.getContentAsString()).contains("Chapter 1");
        verify(usageClient).record(org.mockito.ArgumentMatchers.any(UsageEventRequest.class));
    }

    @Test
    void readMissingContentIs404() throws Exception {
        assertThat(call(get("/internal/content/9999/read"), user()).getStatus()).isEqualTo(404);
    }
}
