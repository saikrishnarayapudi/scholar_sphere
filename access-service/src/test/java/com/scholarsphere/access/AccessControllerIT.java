package com.scholarsphere.access;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarsphere.access.AccessDtos.*;
import com.scholarsphere.common.security.JwtUtil;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class AccessControllerIT {
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;
    @MockBean ContentClient contentClient;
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
        assertThat(call(get("/api/access/grants/me"), null, null).getStatus()).isEqualTo(401);
    }

    @Test
    void subscriberCannotGrant() throws Exception {
        assertThat(call(post("/api/access/grants"), user("alice"), "{\"username\":\"alice\",\"contentId\":1}").getStatus()).isEqualTo(403);
    }

    @Test
    void fullEntitlementFlow() throws Exception {
        when(contentClient.getContent(1L)).thenReturn(new ContentDto(1L, "T", "A", "BOOK", "d"));
        when(contentClient.read(1L)).thenReturn(new ContentReadDto(1L, "T", "A", "protected body"));

        // no grant yet -> 403
        assertThat(call(get("/api/access/read/1"), user("carol"), null).getStatus()).isEqualTo(403);
        assertThat(om.readTree(call(get("/api/access/check/1"), user("carol"), null).getContentAsString()).get("allowed").asBoolean()).isFalse();

        // admin grants -> carol can read, with anti-download headers
        var g = call(post("/api/access/grants"), admin(), "{\"username\":\"carol\",\"contentId\":1,\"validDays\":7}");
        assertThat(g.getStatus()).isEqualTo(201);
        long grantId = om.readTree(g.getContentAsString()).get("id").asLong();

        var read = call(get("/api/access/read/1"), user("carol"), null);
        assertThat(read.getStatus()).isEqualTo(200);
        assertThat(read.getContentAsString()).contains("protected body");
        assertThat(read.getHeader("Cache-Control")).contains("no-store");
        assertThat(read.getHeader("Content-Disposition")).isEqualTo("inline");

        // revoke -> 403 again
        assertThat(call(delete("/api/access/grants/" + grantId), admin(), null).getStatus()).isEqualTo(204);
        assertThat(call(get("/api/access/read/1"), user("carol"), null).getStatus()).isEqualTo(403);
    }

    @Test
    void adminCanReadWithoutGrant() throws Exception {
        when(contentClient.read(2L)).thenReturn(new ContentReadDto(2L, "T", "A", "b"));
        assertThat(call(get("/api/access/read/2"), admin(), null).getStatus()).isEqualTo(200);
    }

    @Test
    void grantForMissingContentMapsTo404() throws Exception {
        Request req = Request.create(Request.HttpMethod.GET, "/api/content/99", Map.of(), (byte[]) null, StandardCharsets.UTF_8, null);
        when(contentClient.getContent(99L)).thenThrow(new FeignException.NotFound("not found", req, null, null));
        assertThat(call(post("/api/access/grants"), admin(), "{\"username\":\"alice\",\"contentId\":99}").getStatus()).isEqualTo(404);
    }

    @Test
    void contentServiceOutageMapsTo503() throws Exception {
        Request req = Request.create(Request.HttpMethod.GET, "/api/content/1", Map.of(), (byte[]) null, StandardCharsets.UTF_8, null);
        when(contentClient.read(anyLong())).thenThrow(new FeignException.ServiceUnavailable("down", req, null, null));
        assertThat(call(get("/api/access/read/3"), admin(), null).getStatus()).isEqualTo(503);
    }
}
