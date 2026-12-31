package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Appointment> list() {
        return service.listAll();
    }

    @GetMapping("/page")
    public PageResponse<Appointment> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "scheduledAt", "status", "createdAt"), "id");
        return PageResponse.of(service.page(pageable));
    }

    @GetMapping("/summary")
    public AppointmentSummary summary() {
        return service.summary();
    }

    @GetMapping("/doctor/{doctorId}")
    public PageResponse<Appointment> byDoctor(
            @PathVariable Long doctorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "scheduledAt", "status", "createdAt"), "scheduledAt");
        return PageResponse.of(service.byDoctor(doctorId, pageable));
    }

    @GetMapping("/doctor/{doctorId}/on-date")
    public PageResponse<Appointment> doctorOnDate(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledAt") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "scheduledAt", "status", "createdAt"), "scheduledAt");
        return PageResponse.of(service.doctorSchedule(doctorId, date, pageable));
    }

    @GetMapping("/patient/{patientId}")
    public PageResponse<Appointment> byPatient(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "scheduledAt", "status", "createdAt"), "scheduledAt");
        return PageResponse.of(service.byPatient(patientId, pageable));
    }

    @GetMapping("/on-date")
    public PageResponse<Appointment> onDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledAt") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "scheduledAt", "status", "createdAt"), "scheduledAt");
        return PageResponse.of(service.onDate(date, pageable));
    }

    @GetMapping("/by-status")
    public PageResponse<Appointment> byStatus(            @RequestParam AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledAt") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "scheduledAt", "status", "createdAt"), "scheduledAt");
        return PageResponse.of(service.byStatus(status, pageable));
    }

    @GetMapping("/upcoming")
    public PageResponse<Appointment> upcoming(
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "scheduledAt") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "scheduledAt", "status", "createdAt"), "scheduledAt");
        return PageResponse.of(service.upcoming(days, pageable));
    }

    @GetMapping("/{id}")
    public Appointment get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment create(@Valid @RequestBody Appointment value) {
        return service.create(value);
    }

    @PutMapping("/{id}")
    public Appointment update(@PathVariable Long id, @Valid @RequestBody Appointment value) {
        return service.update(id, value);
    }

    @PostMapping("/{id}/cancel")
    public Appointment cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PostMapping("/{id}/complete")
    public Appointment complete(@PathVariable Long id) {
        return service.complete(id);
    }

    @PatchMapping("/{id}/reschedule")
    public Appointment reschedule(
            @PathVariable Long id, @Valid @RequestBody RescheduleRequest request) {
        return service.reschedule(id, request.scheduledAt());
    }
}
