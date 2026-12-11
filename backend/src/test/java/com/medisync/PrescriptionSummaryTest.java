package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PrescriptionSummaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void reportsCountsForEveryStatus() throws Exception {
        mockMvc.perform(get("/api/prescriptions/summary")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").isNumber())
            .andExpect(jsonPath("$.active").isNumber())
            .andExpect(jsonPath("$.completed").isNumber())
            .andExpect(jsonPath("$.cancelled").isNumber())
            .andExpect(jsonPath("$.total", Matchers.greaterThanOrEqualTo(0)));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/prescriptions/summary"))
            .andExpect(status().isUnauthorized());
    }
}
