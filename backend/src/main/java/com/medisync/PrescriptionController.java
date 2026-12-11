package com.medisync;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService service;

    public PrescriptionController(PrescriptionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Prescription> list() {
        return service.listAll();
    }

    @GetMapping("/page")
    public PageResponse<Prescription> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "patientId", "doctorId", "medication", "status", "createdAt"), "id");
        return PageResponse.of(service.page(pageable));
    }

    @GetMapping("/summary")
    public PrescriptionSummary summary() {
        return service.summary();
    }

    @GetMapping("/by-status")
    public PageResponse<Prescription> byStatus(
            @RequestParam PrescriptionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "patientId", "doctorId", "medication", "status", "createdAt"), "id");
        return PageResponse.of(service.byStatus(status, pageable));
    }

    @GetMapping("/doctor/{doctorId}")
    public PageResponse<Prescription> byDoctor(
            @PathVariable Long doctorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "patientId", "medication", "status", "createdAt"), "createdAt");
        return PageResponse.of(service.byDoctor(doctorId, pageable));
    }

    @GetMapping("/patient/{patientId}")
    public PageResponse<Prescription> byPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "medication", "status", "createdAt"), "id");
        return PageResponse.of(service.byPatient(patientId, pageable));
    }

    @GetMapping("/{id}")
    public Prescription get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prescription create(@Valid @RequestBody Prescription value) {
        return service.create(value);
    }

    @PutMapping("/{id}")
    public Prescription update(@PathVariable Long id, @Valid @RequestBody Prescription value) {
        return service.update(id, value);
    }

    @PostMapping("/{id}/complete")
    public Prescription complete(@PathVariable Long id) {
        return service.complete(id);
    }

    @PostMapping("/{id}/cancel")
    public Prescription cancel(@PathVariable Long id) {
        return service.cancel(id);
    }
}
