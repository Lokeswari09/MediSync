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
class DoctorExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void downloadsDoctorsAsCsv() throws Exception {
        String marker = "DocCsv" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + marker + "\",\"specialty\":\"General\","
                    + "\"email\":\"" + marker.toLowerCase() + "@example.com\",\"phone\":\"555-0410\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/doctors/export.csv")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                Matchers.containsString("doctors.csv")))
            .andExpect(content().contentTypeCompatibleWith("text/csv"))
            .andExpect(content().string(Matchers.containsString("id,name,specialty,email,phone")))
            .andExpect(content().string(Matchers.containsString(marker)));
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/doctors/export.csv"))
            .andExpect(status().isUnauthorized());
    }
}
