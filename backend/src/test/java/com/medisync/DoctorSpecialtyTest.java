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
class DoctorSpecialtyTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void filtersDoctorsByExactSpecialtyIgnoringCase() throws Exception {
        String marker = "Neuro" + UUID.randomUUID().toString().substring(0, 8);
        createDoctor("Specialty Doctor", marker);
        createDoctor("Other Doctor", "General Medicine");

        mockMvc.perform(get("/api/doctors/by-specialty?specialty=" + marker.toLowerCase())
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].specialty").value(marker));
    }

    @Test
    void rejectsBlankSpecialty() throws Exception {
        mockMvc.perform(get("/api/doctors/by-specialty?specialty=")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isBadRequest());
    }

    private void createDoctor(String name, String specialty) throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"" + name + "\",\"specialty\":\"" + specialty
                    + "\",\"email\":\"spec." + suffix + "@example.com\",\"phone\":\"555-0180\"}"))
            .andExpect(status().isCreated());
    }
}
