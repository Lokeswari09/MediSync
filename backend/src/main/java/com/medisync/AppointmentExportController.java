package com.medisync;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exports the appointment book for scheduling reviews and handovers.
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentExportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final AppointmentRepository repository;

    public AppointmentExportController(AppointmentRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> export() {
        List<Appointment> appointments = repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        StringBuilder csv = new StringBuilder(
            "id,patientId,doctorId,scheduledAt,status,reason,createdAt\n");
        for (Appointment appointment : appointments) {
            csv.append(CsvSupport.row(
                appointment.id,
                appointment.patientId,
                appointment.doctorId,
                appointment.scheduledAt,
                appointment.status,
                appointment.reason,
                appointment.createdAt
            )).append('\n');
        }
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("appointments.csv", StandardCharsets.UTF_8)
                .build()
                .toString())
            .body(csv.toString());
    }
}
