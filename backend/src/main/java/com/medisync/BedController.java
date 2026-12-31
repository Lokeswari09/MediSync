package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Set;
@RestController
@RequestMapping("/api/beds")
public class BedController {

    private final BedService service;

    public BedController(BedService service) {
        this.service = service;
    }

    @GetMapping
    public List<Bed> list() {
        return service.listAll();
    }

    @GetMapping("/page")
    public PageResponse<Bed> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "ward", "bedNumber", "status", "createdAt"), "id");
        return PageResponse.of(service.page(pageable));
    }

    @GetMapping("/summary")
    public BedOccupancySummary summary() {
        return service.summary();
    }

    @GetMapping("/wards")
    public List<WardBedSummary> wards() {
        return service.wardSummaries();
    }

    @GetMapping("/by-ward")
    public PageResponse<Bed> byWard(
            @RequestParam String ward,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "bedNumber") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "ward", "bedNumber", "status", "createdAt"), "bedNumber");
        return PageResponse.of(service.byWard(ward, pageable));
    }

    @GetMapping("/by-status")
    public PageResponse<Bed> byStatus(
            @RequestParam BedStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "ward") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "ward", "bedNumber", "status", "createdAt"), "ward");
        return PageResponse.of(service.byStatus(status, pageable));
    }

    @GetMapping("/{id}")
    public Bed get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Bed create(@Valid @RequestBody Bed value) {
        return service.create(value);
    }

    @PutMapping("/{id}")
    public Bed update(@PathVariable Long id, @Valid @RequestBody Bed value) {
        return service.update(id, value);
    }

    @PostMapping("/{id}/occupy")
    public Bed occupy(@PathVariable Long id) {
        return service.occupy(id);
    }

    @PostMapping("/{id}/release")
    public Bed release(@PathVariable Long id) {
        return service.release(id);
    }

    @PostMapping("/{id}/maintenance")
    public Bed startMaintenance(@PathVariable Long id) {
        return service.startMaintenance(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
