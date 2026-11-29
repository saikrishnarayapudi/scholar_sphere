package com.scholarsphere.access;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scholarsphere.access.AccessDtos.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Consumer-driven contract: the JSON shape content-service must keep providing to access-service. */
class ContentContractTest {
    final ObjectMapper om = new ObjectMapper();

    @Test
    void catalogResponseContract() throws Exception {
        String json = "{\"id\":1,\"title\":\"T\",\"author\":\"A\",\"type\":\"BOOK\",\"description\":\"d\"}";
        ContentDto dto = om.readValue(json, ContentDto.class);
        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.type()).isEqualTo("BOOK");
    }

    @Test
    void readResponseContract() throws Exception {
        String json = "{\"id\":1,\"title\":\"T\",\"author\":\"A\",\"body\":\"text\"}";
        assertThat(om.readValue(json, ContentReadDto.class).body()).isEqualTo("text");
    }
}
