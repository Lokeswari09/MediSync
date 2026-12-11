package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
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
class PrescriptionDoctorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsPrescriptionsIssuedByOneDoctor() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        long patientId = createPatient(marker);
        long doctorId = createDoctor(marker);
        mockMvc.perform(post("/api/prescriptions")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
                    + ",\"medication\":\"Rx " + marker + "\",\"dosage\":\"1 tab\","
                    + "\"frequency\":\"Daily\",\"status\":\"ACTIVE\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/prescriptions/doctor/" + doctorId)
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].medication").value("Rx " + marker));
    }

    @Test
    void returnsNotFoundForUnknownDoctor() throws Exception {
        mockMvc.perform(get("/api/prescriptions/doctor/999999")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isNotFound());
    }

    private long createPatient(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rx Doctor Patient " + marker + "\",\"email\":\"rxd.p." + marker
                    + "@example.com\",\"phone\":\"555-0320\",\"bloodGroup\":\"B+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createDoctor(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rx Doctor " + marker + "\",\"specialty\":\"Cardiology\","
                    + "\"email\":\"rxd.doc." + marker + "@example.com\",\"phone\":\"555-0321\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
