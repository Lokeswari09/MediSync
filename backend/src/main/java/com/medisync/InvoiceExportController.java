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
 * Exports the invoice ledger for finance reconciliation.
 */
@RestController
@RequestMapping("/api/invoices")
public class InvoiceExportController {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final InvoiceRepository repository;

    public InvoiceExportController(InvoiceRepository repository) {
        this.repository = repository;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<String> export() {
        List<Invoice> invoices = repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        StringBuilder csv = new StringBuilder(
            "id,patientId,description,amount,status,createdAt\n");
        for (Invoice invoice : invoices) {
            csv.append(CsvSupport.row(
                invoice.id,
                invoice.patientId,
                invoice.description,
                invoice.amount,
                invoice.status,
                invoice.createdAt
            )).append('\n');
        }
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename("invoices.csv", StandardCharsets.UTF_8)
                .build()
                .toString())
            .body(csv.toString());
    }
}
