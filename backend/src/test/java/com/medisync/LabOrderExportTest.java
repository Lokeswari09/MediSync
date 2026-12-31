package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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
class LabOrderExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void downloadsLabOrdersAsCsv() throws Exception {
        String marker = "LabCsv" + UUID.randomUUID().toString().substring(0, 8);
        String patientBody = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + marker + " Patient\",\"email\":\"" + marker.toLowerCase()
                    + "@example.com\",\"phone\":\"555-0400\",\"bloodGroup\":\"B+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long patientId = ((Number) JsonPath.read(patientBody, "$.id")).longValue();

        mockMvc.perform(post("/api/lab-orders")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"testName\":\"" + marker
                    + "\",\"status\":\"PENDING\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/lab-orders/export.csv")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                Matchers.containsString("lab-orders.csv")))
            .andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(content().string(Matchers.containsString("id,patientId,testName,status,result")))
            .andExpect(content().string(Matchers.containsString(marker)));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/lab-orders/export.csv"))
            .andExpect(status().isUnauthorized());
    }
}
