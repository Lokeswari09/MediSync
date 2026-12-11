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
class DoctorSearchTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void findsDoctorBySpecialty() throws Exception {
        String marker = "Cardio" + UUID.randomUUID().toString().substring(0, 8);
        mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Search Doctor\",\"specialty\":\"" + marker
                    + "\",\"email\":\"" + marker.toLowerCase()
                    + "@example.com\",\"phone\":\"555-0143\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/doctors/search?q=" + marker.toLowerCase())
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].specialty").value(marker));
    }
}
