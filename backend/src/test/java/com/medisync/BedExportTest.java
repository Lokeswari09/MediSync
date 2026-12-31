package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
class BedExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void downloadsBedsAsCsv() throws Exception {
        String ward = "WardCsv" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/beds")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ward\":\"" + ward + "\",\"bedNumber\":\"C-1\","
                    + "\"status\":\"AVAILABLE\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/beds/export.csv")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                Matchers.containsString("beds.csv")))
            .andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(content().string(Matchers.containsString("id,ward,bedNumber,status")))
            .andExpect(content().string(Matchers.containsString(ward)));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/beds/export.csv"))
            .andExpect(status().isUnauthorized());
    }
}
