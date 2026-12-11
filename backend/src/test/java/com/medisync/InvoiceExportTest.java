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
class InvoiceExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void downloadsInvoicesAsCsv() throws Exception {
        String marker = "Bill" + UUID.randomUUID().toString().substring(0, 8);
        String patientBody = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + marker + " Patient\",\"email\":\"" + marker.toLowerCase()
                    + "@example.com\",\"phone\":\"555-0210\",\"bloodGroup\":\"A+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long patientId = ((Number) JsonPath.read(patientBody, "$.id")).longValue();

        mockMvc.perform(post("/api/invoices")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"description\":\"" + marker
                    + " consultation\",\"amount\":42.50,\"status\":\"UNPAID\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/invoices/export.csv")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                Matchers.containsString("invoices.csv")))
            .andExpect(content().string(Matchers.containsString("id,patientId,description,amount,status")))
            .andExpect(content().string(Matchers.containsString(marker + " consultation")));
    }
}
