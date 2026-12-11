package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.hamcrest.Matchers;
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
class BedSummaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void reportsCapacityAndOccupancyRate() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/beds")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ward\":\"Ward " + marker + "\",\"bedNumber\":\"B-" + marker
                    + "\",\"status\":\"OCCUPIED\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/beds/summary")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(Matchers.greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.occupied").value(Matchers.greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.occupancyRate").isNumber());
    }
}
