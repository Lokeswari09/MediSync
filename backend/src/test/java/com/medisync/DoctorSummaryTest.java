package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class DoctorSummaryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void countsDoctorsPerSpecialty() throws Exception {
        String specialty = "Spec" + UUID.randomUUID().toString().substring(0, 8);
        createDoctor(specialty);

        mockMvc.perform(get("/api/doctors/summary")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").isNumber())
            .andExpect(jsonPath("$.bySpecialty." + specialty).value(1));
    }

    private void createDoctor(String specialty) throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Summary " + marker + "\",\"specialty\":\"" + specialty
                    + "\",\"email\":\"ds." + marker + "@example.com\",\"phone\":\"555-0340\"}"))
            .andExpect(status().isCreated());
    }
}
