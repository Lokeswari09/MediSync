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
class BedWardFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsBedsForOneWardIgnoringCase() throws Exception {
        String ward = "Ward" + UUID.randomUUID().toString().substring(0, 8);
        createBed(ward, "A-1");
        createBed("Other Ward", "A-1");

        mockMvc.perform(get("/api/beds/by-ward?ward=" + ward.toLowerCase())
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].ward").value(ward))
            .andExpect(jsonPath("$.content[0].bedNumber").value("A-1"));
    }

    @Test
    void rejectsBlankWard() throws Exception {
        mockMvc.perform(get("/api/beds/by-ward?ward=")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isBadRequest());
    }

    private void createBed(String ward, String bedNumber) throws Exception {
        mockMvc.perform(post("/api/beds")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ward\":\"" + ward + "\",\"bedNumber\":\"" + bedNumber
                    + "\",\"status\":\"AVAILABLE\"}"))
            .andExpect(status().isCreated());
    }
}
