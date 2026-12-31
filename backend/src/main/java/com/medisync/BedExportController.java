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
 * Exports the bed register grouped by ward for housekeeping reviews.
 */
@RestController
@RequestMapping("/api/beds")
public class BedExportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final BedRepository repository;

    public BedExportController(BedRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> export() {
        List<Bed> beds = repository.findAll(Sort.by("ward", "bedNumber"));
        StringBuilder csv = new StringBuilder("id,ward,bedNumber,status\n");
        for (Bed bed : beds) {
            csv.append(CsvSupport.row(
                bed.id,
                bed.ward,
                bed.bedNumber,
                bed.status
            )).append('\n');
        }
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("beds.csv", StandardCharsets.UTF_8)
                .build()
                .toString())
            .body(csv.toString());
    }
}
