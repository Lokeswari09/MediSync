package com.medisync;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDateTime;
import java.util.UUID;
import org.hamcrest.Matchers;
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
class AppointmentExportTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void downloadsAppointmentsAsCsv() throws Exception {
        String marker = UUID.randomUUID().toString().substring(0, 8);
        long patientId = createPatient(marker);
        long doctorId = createDoctor(marker);
        LocalDateTime slot = LocalDateTime.now().plusDays(2)
            .withHour(11).withMinute(0).withSecond(0).withNano(0);

        mockMvc.perform(post("/api/appointments")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":" + patientId + ",\"doctorId\":" + doctorId
                    + ",\"scheduledAt\":\"" + slot + "\",\"status\":\"SCHEDULED\","
                    + "\"reason\":\"Export " + marker + "\"}"))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/api/appointments/export.csv")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                Matchers.containsString("appointments.csv")))
            .andExpect(content().string(Matchers.containsString("id,patientId,doctorId,scheduledAt")))
            .andExpect(content().string(Matchers.containsString("Export " + marker)));
    }

    private long createPatient(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/patients")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Export Patient " + marker + "\",\"email\":\"exp." + marker
                    + "@example.com\",\"phone\":\"555-0220\",\"bloodGroup\":\"O+\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createDoctor(String marker) throws Exception {
        String body = mockMvc.perform(post("/api/doctors")
                .header(HttpHeaders.AUTHORIZATION, TestAuth.adminHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Export Doctor " + marker + "\",\"specialty\":\"General\","
                    + "\"email\":\"exp.doc." + marker + "@example.com\",\"phone\":\"555-0221\"}"))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
}
