package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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
class MedicineInventoryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesLowStockAndExpiringMedicines() throws Exception {
        String marker = "Inventory" + UUID.randomUUID().toString().substring(0, 8);
        String expiry = LocalDate.now().plusDays(10).toString();
        mockMvc.perform(post("/api/medicines")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + marker + "\",\"batch\":\"B-1\",\"quantity\":2,"
                    + "\"expiryDate\":\"" + expiry + "\",\"unitPrice\":1.50}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/medicines/low-stock?threshold=5")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.name == '" + marker + "')]").isNotEmpty());

        mockMvc.perform(get("/api/medicines/expiring?days=30")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.name == '" + marker + "')]").isNotEmpty());

        mockMvc.perform(get("/api/medicines/search?q=" + marker.toLowerCase())
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void rejectsInvalidExpiryWindow() throws Exception {
        mockMvc.perform(get("/api/medicines/expiring?days=0")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isBadRequest());
    }
}
