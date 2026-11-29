package com.scholarsphere.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarsphere.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.lang.NonNull;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class AuthControllerIT {
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwtUtil;
    final ObjectMapper om = new ObjectMapper();

    MockHttpServletResponse postRequest(@NonNull String url, @NonNull String json) throws Exception {
        return mvc.perform(post(url).contentType("application/json").content(json)).andReturn().getResponse();
    }

    @Test
    void adminLoginReturnsValidJwtWithRoles() throws Exception {
        var res = postRequest("/auth/login", "{\"username\":\"admin\",\"password\":\"admin123\"}");
        assertThat(res.getStatus()).isEqualTo(200);
        JsonNode body = om.readTree(res.getContentAsString());
        var claims = jwtUtil.parse(body.get("token").asText());
        assertThat(claims.getSubject()).isEqualTo("admin");
        assertThat(jwtUtil.roles(claims)).contains("ADMIN");
    }

    @Test
    void wrongPasswordIs401() throws Exception {
        assertThat(postRequest("/auth/login", "{\"username\":\"admin\",\"password\":\"nope\"}").getStatus()).isEqualTo(401);
    }

    @Test
    void registerThenLoginAsSubscriberOnly() throws Exception {
        assertThat(postRequest("/auth/register", "{\"username\":\"newuser\",\"password\":\"secret1\"}").getStatus()).isEqualTo(201);
        var res = postRequest("/auth/login", "{\"username\":\"newuser\",\"password\":\"secret1\"}");
        assertThat(om.readTree(res.getContentAsString()).get("roles").toString()).isEqualTo("[\"SUBSCRIBER\"]");
    }

    @Test
    void duplicateRegistrationIs409() throws Exception {
        postRequest("/auth/register", "{\"username\":\"dup\",\"password\":\"secret1\"}");
        assertThat(postRequest("/auth/register", "{\"username\":\"dup\",\"password\":\"secret1\"}").getStatus()).isEqualTo(409);
    }

    @Test
    void invalidPayloadIs400() throws Exception {
        assertThat(postRequest("/auth/register", "{\"username\":\"a\",\"password\":\"1\"}").getStatus()).isEqualTo(400);
    }
}
