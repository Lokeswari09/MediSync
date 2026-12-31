package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BedStatusFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void filtersBedsByStatus() throws Exception {
        String ward = "StatusWard" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/beds")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ward\":\"" + ward + "\",\"bedNumber\":\"M-1\","
                    + "\"status\":\"MAINTENANCE\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/beds/by-status?status=MAINTENANCE")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.ward == '" + ward + "')]").isNotEmpty());
    }

    @Test
    void rejectsUnknownStatus() throws Exception {
        mockMvc.perform(get("/api/beds/by-status?status=BOGUS")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isBadRequest());
    }
}
