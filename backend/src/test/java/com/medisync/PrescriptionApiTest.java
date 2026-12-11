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
class PrescriptionApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void supportsTheFullPrescriptionLifecycle() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        long patientId = createPatient(marker);
        long doctorId = createDoctor(marker);

        String created = mockMvc.perform(post("/api/prescriptions")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(patientId, doctorId, "Active " + marker, "ACTIVE")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andReturn().getResponse().getContentAsString();
        long activeId = ((Number) JsonPath.read(created, "$.id")).longValue();

        mockMvc.perform(get("/api/prescriptions/patient/" + patientId)
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.medication == 'Active " + marker + "')]").isNotEmpty());

        mockMvc.perform(post("/api/prescriptions/" + activeId + "/complete")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(post("/api/prescriptions/" + activeId + "/cancel")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isConflict());

        String second = mockMvc.perform(post("/api/prescriptions")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(patientId, doctorId, "Cancelled " + marker, "ACTIVE")))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        long cancelId = ((Number) JsonPath.read(second, "$.id")).longValue();

        mockMvc.perform(post("/api/prescriptions/" + cancelId + "/cancel")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(post("/api/prescriptions/" + cancelId + "/complete")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isConflict());
    }

    @Test
    void rejectsPrescriptionForUnknownPatient() throws Exception {
        mockMvc.perform(post("/api/prescriptions")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body(999999L, 999999L, "Unknown", "ACTIVE")))
            .andExpect(status().isBadRequest());
    }

    @Test
    void requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/prescriptions"))
            .andExpect(status().isUnauthorized());
    }

    private String body(long patientId, long doctorId, String medication, String status) {
        return "{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
            + ",\"medication\":\"" + medication + "\",\"dosage\":\"500 mg\","
            + "\"frequency\":\"Twice daily\",\"status\":\"" + status + "\"}";
    }

    private long createPatient(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rx Patient " + marker + "\",\"email\":\"rx." + marker
                    + "@example.com\",\"phone\":\"555-0230\",\"bloodGroup\":\"A+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createDoctor(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rx Doctor " + marker + "\",\"specialty\":\"General\","
                    + "\"email\":\"rx.doc." + marker + "@example.com\",\"phone\":\"555-0231\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
