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
class AppointmentUpcomingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsScheduledAppointmentsInsideTheWindow() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        long patientId = createPatient(marker);
        long doctorId = createDoctor(marker);
        LocalDateTime slot = LocalDateTime.now().plusDays(3)
            .withHour(9).withMinute(30).withSecond(0).withNano(0);

        mockMvc.perform(post("/api/appointments")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
                    + ",\"scheduledAt\":\"" + slot + "\",\"status\":\"SCHEDULED\","
                    + "\"reason\":\"Upcoming " + marker + "\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/appointments/upcoming?days=7&size=100")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[?(@.reason == 'Upcoming " + marker + "')]").isNotEmpty());
    }

    @Test
    void rejectsWindowOutsideAllowedRange() throws Exception {
        mockMvc.perform(get("/api/appointments/upcoming?days=500")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isBadRequest());
    }

    private long createPatient(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Upcoming Patient " + marker + "\",\"email\":\"up." + marker
                    + "@example.com\",\"phone\":\"555-0190\",\"bloodGroup\":\"B+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createDoctor(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Upcoming Doctor " + marker + "\",\"specialty\":\"General\","
                    + "\"email\":\"up.doc." + marker + "@example.com\",\"phone\":\"555-0191\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
