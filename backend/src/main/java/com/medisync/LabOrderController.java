package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Set;
@RestController
@RequestMapping("/api/lab-orders")
public class LabOrderController {

    private final LabOrderService service;

    public LabOrderController(LabOrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<LabOrder> list() {
        return service.listAll();
    }

    @GetMapping("/page")
    public PageResponse<LabOrder> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "testName", "status", "createdAt"), "id");
        return PageResponse.of(service.page(pageable));
    }

    @GetMapping("/search")
    public PageResponse<LabOrder> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "testName", "status", "createdAt"), "id");
        return PageResponse.of(service.search(q, pageable));
    }

    @GetMapping("/by-status")
    public PageResponse<LabOrder> byStatus(
            @RequestParam LabOrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "testName", "status", "createdAt"), "id");
        return PageResponse.of(service.byStatus(status, pageable));
    }

    @GetMapping("/summary")
    public LabOrderSummary summary() {
        return service.summary();
    }

    @GetMapping("/patient/{patientId}")
    public PageResponse<LabOrder> byPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "testName", "status", "createdAt"), "createdAt");
        return PageResponse.of(service.byPatient(patientId, pageable));
    }

    @GetMapping("/{id}")
    public LabOrder get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LabOrder create(@Valid @RequestBody LabOrder value) {
        return service.create(value);
    }

    @PutMapping("/{id}")
    public LabOrder update(@PathVariable Long id, @Valid @RequestBody LabOrder value) {
        return service.update(id, value);
    }

    @PatchMapping("/{id}/complete")
    public LabOrder complete(@PathVariable Long id, @Valid @RequestBody LabResultRequest request) {
        return service.complete(id, request.result());
    }
}
