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
 * Exports the clinician directory for administrative reporting.
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorExportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final DoctorRepository repository;

    public DoctorExportController(DoctorRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> export() {
        List<Doctor> doctors = repository.findAll(Sort.by("name"));
        StringBuilder csv = new StringBuilder("id,name,specialty,email,phone\n");
        for (Doctor doctor : doctors) {
            csv.append(CsvSupport.row(
                doctor.id,
                doctor.name,
                doctor.specialty,
                doctor.email,
                doctor.phone
            )).append('\n');
        }
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("doctors.csv", StandardCharsets.UTF_8)
                .build()
                .toString())
            .body(csv.toString());
    }
}
