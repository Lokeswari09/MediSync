package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDateTime;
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
class AppointmentPatientTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsAppointmentsForOnePatient() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        long patientId = createPatient(marker);
        long doctorId = createDoctor(marker);
        LocalDateTime slot = LocalDateTime.now().plusDays(7)
            .withHour(16).withMinute(45).withSecond(0).withNano(0);
        mockMvc.perform(post("/api/appointments")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
                    + ",\"scheduledAt\":\"" + slot + "\",\"status\":\"SCHEDULED\","
                    + "\"reason\":\"Patient " + marker + "\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/appointments/patient/" + patientId)
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].reason").value("Patient " + marker));
    }

    @Test
    void returnsNotFoundForUnknownPatient() throws Exception {
        mockMvc.perform(get("/api/appointments/patient/999999")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isNotFound());
    }

    private long createPatient(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Patient Appt " + marker + "\",\"email\":\"pa.p." + marker
                    + "@example.com\",\"phone\":\"555-0350\",\"bloodGroup\":\"A+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createDoctor(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Patient Appt Doctor " + marker + "\",\"specialty\":\"General\","
                    + "\"email\":\"pa.doc." + marker + "@example.com\",\"phone\":\"555-0351\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
