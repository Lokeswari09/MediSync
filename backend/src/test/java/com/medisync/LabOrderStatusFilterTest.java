package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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
class LabOrderStatusFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void filtersLabOrdersByStatus() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        String patientBody = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Lab Filter " + marker + "\",\"email\":\"labfilter."
                    + marker + "@example.com\",\"phone\":\"555-0250\",\"bloodGroup\":\"O+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long patientId = ((Number) JsonPath.read(patientBody, "$.id")).longValue();

        mockMvc.perform(post("/api/lab-orders")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"testName\":\"Pending "
                    + marker + "\",\"status\":\"PENDING\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/lab-orders/by-status?status=PENDING&size=100")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.testName == 'Pending " + marker + "')]").isNotEmpty())
            .andExpect(jsonPath("$.content[0].status").value("PENDING"));
    }
}
