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
class MedicineExpiryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsOnlyAlreadyExpiredBatches() throws Exception {
        String expiredName = "Expired" + UUID.randomUUID().toString().substring(0, 8);
        String freshName = "Fresh" + UUID.randomUUID().toString().substring(0, 8);
        createMedicine(expiredName, LocalDate.now().minusDays(3));
        createMedicine(freshName, LocalDate.now().plusDays(90));

        mockMvc.perform(get("/api/medicines/expired?size=100")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.name == '" + expiredName + "')]").isNotEmpty())
            .andExpect(jsonPath("$.content[?(@.name == '" + freshName + "')]").isEmpty());
    }

    private void createMedicine(String name, LocalDate expiry) throws Exception {
        mockMvc.perform(post("/api/medicines")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\",\"batch\":\"B-1\",\"quantity\":5,"
                    + "\"expiryDate\":\"" + expiry + "\",\"unitPrice\":1.00}"))
            .andExpect(status().isCreated());
    }
}
