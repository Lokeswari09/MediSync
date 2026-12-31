package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class DashboardSummaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsCountsForEveryModule() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.patients").isNumber())
            .andExpect(jsonPath("$.doctors").isNumber())
            .andExpect(jsonPath("$.appointments").isNumber())
            .andExpect(jsonPath("$.scheduledAppointments").isNumber())
            .andExpect(jsonPath("$.prescriptions").isNumber())
            .andExpect(jsonPath("$.invoices").isNumber())
            .andExpect(jsonPath("$.unpaidInvoices").isNumber())
            .andExpect(jsonPath("$.labOrders").isNumber())
            .andExpect(jsonPath("$.pendingLabOrders").isNumber())
            .andExpect(jsonPath("$.medicines").isNumber())
            .andExpect(jsonPath("$.lowStockMedicines").isNumber())
            .andExpect(jsonPath("$.expiredMedicines").isNumber())
            .andExpect(jsonPath("$.beds").isNumber())
            .andExpect(jsonPath("$.availableBeds").isNumber());
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
            .andExpect(status().isUnauthorized());
    }
}
