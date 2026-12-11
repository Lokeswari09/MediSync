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
class PrescriptionStatusFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void filtersPrescriptionsByStatus() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        long patientId = createPatient(marker);
        long doctorId = createDoctor(marker);
        createPrescription(patientId, doctorId, "Active " + marker, "ACTIVE");
        createPrescription(patientId, doctorId, "Completed " + marker, "COMPLETED");

        mockMvc.perform(get("/api/prescriptions/by-status?status=ACTIVE&size=100")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.medication == 'Active " + marker + "')]").isNotEmpty())
            .andExpect(jsonPath("$.content[?(@.medication == 'Completed " + marker + "')]").isEmpty())
            .andExpect(jsonPath("$.content[0].status").value("ACTIVE"));
    }

    @Test
    void rejectsUnknownStatus() throws Exception {
        mockMvc.perform(get("/api/prescriptions/by-status?status=BOGUS")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isBadRequest());
    }

    private void createPrescription(long patientId, long doctorId, String medication, String status)
            throws Exception {
        mockMvc.perform(post("/api/prescriptions")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
                    + ",\"medication\":\"" + medication + "\",\"dosage\":\"500 mg\","
                    + "\"frequency\":\"Twice daily\",\"status\":\"" + status + "\"}"))
            .andExpect(status().isCreated());
    }

    private long createPatient(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rx Filter " + marker + "\",\"email\":\"rx.filter." + marker
                    + "@example.com\",\"phone\":\"555-0260\",\"bloodGroup\":\"A+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createDoctor(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rx Filter Doctor " + marker + "\",\"specialty\":\"General\","
                    + "\"email\":\"rx.filter.doc." + marker + "@example.com\",\"phone\":\"555-0261\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
