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
class MedicineExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void downloadsMedicinesAsCsv() throws Exception {
        String marker = "MedCsv" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/medicines")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + marker + "\",\"batch\":\"B-01\",\"quantity\":40,"
                    + "\"expiryDate\":\"2027-06-30\",\"unitPrice\":5.50}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/medicines/export.csv")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                Matchers.containsString("medicines.csv")))
            .andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(content().string(Matchers.containsString(
                "id,name,batch,quantity,expiryDate,unitPrice")))
            .andExpect(content().string(Matchers.containsString(marker)));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/medicines/export.csv"))
            .andExpect(status().isUnauthorized());
    }
}
