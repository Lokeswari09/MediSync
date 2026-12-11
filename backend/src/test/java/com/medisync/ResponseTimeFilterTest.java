package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ResponseTimeFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void reportsResponseTimeOnEveryRequest() throws Exception {
        mockMvc.perform(get("/api/health"))
            .andExpect(status().isOk())
            .andExpect(header().string(ResponseTimeFilter.HEADER, Matchers.matchesPattern("\\d+")));
    }

    @Test
    void reportsResponseTimeOnErrorsToo() throws Exception {
        mockMvc.perform(get("/api/patients/999999"))
            .andExpect(header().string(ResponseTimeFilter.HEADER, Matchers.matchesPattern("\\d+")));
    }
}
