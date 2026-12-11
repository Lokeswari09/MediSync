package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RequestIdFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void echoesValidClientRequestId() throws Exception {
        mockMvc.perform(get("/api/health").header(RequestIdFilter.HEADER, "client-request-1234"))
            .andExpect(status().isOk())
            .andExpect(header().string(RequestIdFilter.HEADER, "client-request-1234"));
    }

    @Test
    void generatesRequestIdWhenHeaderIsMissing() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(header().exists(RequestIdFilter.HEADER))
            .andReturn();

        String requestId = result.getResponse().getHeader(RequestIdFilter.HEADER);
        assertThat(requestId).matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }

    @Test
    void replacesUnsafeClientRequestId() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/health").header(RequestIdFilter.HEADER, "bad id!"))
            .andExpect(status().isOk())
            .andReturn();

        assertThat(result.getResponse().getHeader(RequestIdFilter.HEADER)).isNotEqualTo("bad id!");
    }
}
