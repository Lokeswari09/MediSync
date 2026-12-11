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
class PatientHistoryTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void aggregatesRecentClinicalRecords() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        long patientId = createPatient(marker);
        long doctorId = createDoctor(marker);
        createAppointment(patientId, doctorId, marker);
        createLabOrder(patientId, marker);
        createPrescription(patientId, doctorId, marker);

        mockMvc.perform(get("/api/patients/" + patientId + "/history")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.patientId").value(patientId))
            .andExpect(jsonPath("$.patientName").value("History Patient " + marker))
            .andExpect(jsonPath("$.appointmentCount").value(1))
            .andExpect(jsonPath("$.labOrderCount").value(1))
            .andExpect(jsonPath("$.prescriptionCount").value(1))
            .andExpect(jsonPath("$.recentAppointments[0].reason").value("History " + marker))
            .andExpect(jsonPath("$.recentLabOrders[0].testName").value("CBC " + marker))
            .andExpect(jsonPath("$.recentPrescriptions[0].medication").value("Amoxicillin " + marker));
    }

    @Test
    void returnsNotFoundForUnknownPatient() throws Exception {
        mockMvc.perform(get("/api/patients/999999/history")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isNotFound());
    }

    private long createPatient(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"History Patient " + marker + "\",\"email\":\"hist." + marker
                    + "@example.com\",\"phone\":\"555-0280\",\"bloodGroup\":\"B+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createDoctor(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"History Doctor " + marker + "\",\"specialty\":\"General\","
                    + "\"email\":\"hist.doc." + marker + "@example.com\",\"phone\":\"555-0281\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private void createAppointment(long patientId, long doctorId, String marker) throws Exception {
        LocalDateTime slot = LocalDateTime.now().plusDays(4)
            .withHour(14).withMinute(0).withSecond(0).withNano(0);
        mockMvc.perform(post("/api/appointments")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
                    + ",\"scheduledAt\":\"" + slot + "\",\"status\":\"SCHEDULED\","
                    + "\"reason\":\"History " + marker + "\"}"))
            .andExpect(status().isCreated());
    }

    private void createLabOrder(long patientId, String marker) throws Exception {
        mockMvc.perform(post("/api/lab-orders")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"testName\":\"CBC " + marker
                    + "\",\"status\":\"PENDING\"}"))
            .andExpect(status().isCreated());
    }

    private void createPrescription(long patientId, long doctorId, String marker) throws Exception {
        mockMvc.perform(post("/api/prescriptions")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
                    + ",\"medication\":\"Amoxicillin " + marker + "\",\"dosage\":\"500 mg\","
                    + "\"frequency\":\"Three times daily\",\"status\":\"ACTIVE\"}"))
            .andExpect(status().isCreated());
    }
}
