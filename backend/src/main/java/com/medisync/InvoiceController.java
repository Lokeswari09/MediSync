package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Set;
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @GetMapping
    public List<Invoice> list() {
        return service.listAll();
    }

    @GetMapping("/page")
    public PageResponse<Invoice> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "amount", "status", "createdAt"), "id");
        return PageResponse.of(service.page(pageable));
    }

    @GetMapping("/search")
    public PageResponse<Invoice> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "amount", "status", "createdAt"), "id");
        return PageResponse.of(service.search(q, pageable));
    }

    @GetMapping("/by-status")
    public PageResponse<Invoice> byStatus(
            @RequestParam InvoiceStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "amount", "status", "createdAt"), "id");
        return PageResponse.of(service.byStatus(status, pageable));
    }

    @GetMapping("/summary")
    public InvoiceSummary summary() {
        return service.summary();
    }

    @GetMapping("/patient/{patientId}")
    public PageResponse<Invoice> byPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "amount", "status", "createdAt"), "createdAt");
        return PageResponse.of(service.byPatient(patientId, pageable));
    }

    @GetMapping("/patient/{patientId}/summary")
    public InvoiceSummary patientSummary(@PathVariable Long patientId) {
        return service.patientSummary(patientId);
    }

    @GetMapping("/{id}")
    public Invoice get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Invoice create(@Valid @RequestBody Invoice value) {
        return service.create(value);
    }

    @PutMapping("/{id}")
    public Invoice update(@PathVariable Long id, @Valid @RequestBody Invoice value) {
        return service.update(id, value);
    }

    @PostMapping("/{id}/pay")
    public Invoice pay(@PathVariable Long id) {
        return service.pay(id);
    }

    @PostMapping("/{id}/void")
    public Invoice voidInvoice(@PathVariable Long id) {
        return service.voidInvoice(id);
    }
}
