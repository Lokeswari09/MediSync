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
class PatientPaginationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsRequestedPageWithMetadata() throws Exception {
        for (int i = 0; i < 3; i++) {
            String email = "page.test." + UUID.randomUUID() + "@example.com";
            mockMvc.perform(post("/api/patients")
                    .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"name\":\"Page Test\",\"email\":\"" + email
                        + "\",\"phone\":\"555-0100\",\"bloodGroup\":\"O+\"}"))
                .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/patients/page?page=0&size=2&sort=name&direction=asc")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(2))
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    void rejectsInvalidPageSize() throws Exception {
        mockMvc.perform(get("/api/patients/page?size=1000")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isBadRequest());
    }
}
