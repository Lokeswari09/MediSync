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
class InvoiceSummaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void aggregatesOutstandingAndPaidAmounts() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        String patientBody = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Billing Patient " + marker + "\",\"email\":\"billing."
                    + marker + "@example.com\",\"phone\":\"555-0160\",\"bloodGroup\":\"AB+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long patientId = ((Number) JsonPath.read(patientBody, "$.id")).longValue();

        createInvoice(patientId, "12.34", "UNPAID");
        createInvoice(patientId, "50.00", "PAID");

        mockMvc.perform(get("/api/invoices/summary")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.unpaidCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.paidCount").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.unpaidTotal").isNumber())
            .andExpect(jsonPath("$.paidTotal").isNumber());
    }

    private void createInvoice(long patientId, String amount, String status) throws Exception {
        mockMvc.perform(post("/api/invoices")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"description\":\"Billing test\","
                    + "\"amount\":" + amount + ",\"status\":\"" + status + "\"}"))
            .andExpect(status().isCreated());
    }
}
