package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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
class MedicineInventorySummaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void reportsLowStockExpiringAndExpiredCounts() throws Exception {
        createMedicine("Low " + suffix(), 2, LocalDate.now().plusDays(10));
        createMedicine("Expired " + suffix(), 50, LocalDate.now().minusDays(2));

        mockMvc.perform(get("/api/medicines/summary")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total", Matchers.greaterThanOrEqualTo(2)))
            .andExpect(jsonPath("$.lowStock", Matchers.greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.expiringSoon", Matchers.greaterThanOrEqualTo(1)))
            .andExpect(jsonPath("$.expired", Matchers.greaterThanOrEqualTo(1)));
    }

    private static String suffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private void createMedicine(String name, int quantity, LocalDate expiry) throws Exception {
        mockMvc.perform(post("/api/medicines")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\",\"batch\":\"B-1\",\"quantity\":" + quantity
                    + ",\"expiryDate\":\"" + expiry + "\",\"unitPrice\":2.50}"))
            .andExpect(status().isCreated());
    }
}
