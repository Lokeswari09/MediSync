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
class InvoiceStatusFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void filtersInvoicesByStatus() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        String patientBody = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Filter Patient " + marker + "\",\"email\":\"filter."
                    + marker + "@example.com\",\"phone\":\"555-0240\",\"bloodGroup\":\"AB+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long patientId = ((Number) JsonPath.read(patientBody, "$.id")).longValue();

        createInvoice(patientId, marker + " unpaid", "UNPAID");
        createInvoice(patientId, marker + " paid", "PAID");

        mockMvc.perform(get("/api/invoices/by-status?status=UNPAID&size=100")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.description == '" + marker + " unpaid')]").isNotEmpty())
            .andExpect(jsonPath("$.content[?(@.description == '" + marker + " paid')]").isEmpty())
            .andExpect(jsonPath("$.content[0].status").value("UNPAID"));
    }

    private void createInvoice(long patientId, String description, String status) throws Exception {
        mockMvc.perform(post("/api/invoices")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"description\":\"" + description
                    + "\",\"amount\":10.00,\"status\":\"" + status + "\"}"))
            .andExpect(status().isCreated());
    }
}
