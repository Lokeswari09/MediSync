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
 * Exports prescriptions for pharmacy hand-off and medication review.
 */
@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionExportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final PrescriptionRepository repository;

    public PrescriptionExportController(PrescriptionRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> export() {
        List<Prescription> prescriptions = repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        StringBuilder csv = new StringBuilder(
            "id,patientId,doctorId,medication,dosage,frequency,status,createdAt\n");
        for (Prescription prescription : prescriptions) {
            csv.append(CsvSupport.row(
                prescription.id,
                prescription.patientId,
                prescription.doctorId,
                prescription.medication,
                prescription.dosage,
                prescription.frequency,
                prescription.status,
                prescription.createdAt
            )).append('\n');
        }
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("prescriptions.csv", StandardCharsets.UTF_8)
                .build()
                .toString())
            .body(csv.toString());
    }
}
