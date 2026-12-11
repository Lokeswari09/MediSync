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
 * Streams the patient register as a spreadsheet-friendly CSV download.
 */
@RestController
@RequestMapping("/api/patients")
public class PatientExportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final PatientRepository repository;

    public PatientExportController(PatientRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> export() {
        List<Patient> patients = repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        StringBuilder csv = new StringBuilder("id,name,email,phone,bloodGroup,createdAt\n");
        for (Patient patient : patients) {
            csv.append(CsvSupport.row(
                patient.id,
                patient.name,
                patient.email,
                patient.phone,
                patient.bloodGroup,
                patient.createdAt
            )).append('\n');
        }
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("patients.csv", StandardCharsets.UTF_8)
                .build()
                .toString())
            .body(csv.toString());
    }
}
