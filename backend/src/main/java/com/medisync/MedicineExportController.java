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
 * Exports the pharmacy catalogue and batch stock levels.
 */
@RestController
@RequestMapping("/api/medicines")
public class MedicineExportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final MedicineRepository repository;

    public MedicineExportController(MedicineRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> export() {
        List<Medicine> medicines = repository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        StringBuilder csv = new StringBuilder(
            "id,name,batch,quantity,expiryDate,unitPrice\n");
        for (Medicine medicine : medicines) {
            csv.append(CsvSupport.row(
                medicine.id,
                medicine.name,
                medicine.batch,
                medicine.quantity,
                medicine.expiryDate,
                medicine.unitPrice
            )).append('\n');
        }
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("medicines.csv", StandardCharsets.UTF_8)
                .build()
                .toString())
            .body(csv.toString());
    }
}
