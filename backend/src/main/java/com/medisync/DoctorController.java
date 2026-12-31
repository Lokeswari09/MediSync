package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.Set;
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService service;

    public DoctorController(DoctorService service) {
        this.service = service;
    }

    @GetMapping
    public List<Doctor> list() {
        return service.listAll();
    }

    @GetMapping("/page")
    public PageResponse<Doctor> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "specialty", "email", "createdAt"), "id");
        return PageResponse.of(service.page(pageable));
    }

    @GetMapping("/search")
    public PageResponse<Doctor> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "specialty", "email", "createdAt"), "id");
        return PageResponse.of(service.search(q, pageable));
    }

    @GetMapping("/by-specialty")
    public PageResponse<Doctor> bySpecialty(
            @RequestParam String specialty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        var pageable = PageRequests.of(
            page, size, sort, direction,
            Set.of("id", "name", "specialty", "email", "createdAt"), "name");
        return PageResponse.of(service.bySpecialty(specialty, pageable));
    }

    @GetMapping("/summary")
    public DoctorSummary summary() {
        return service.summary();
    }

    @GetMapping("/{id}")
    public Doctor get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Doctor create(@Valid @RequestBody Doctor value) {
        return service.create(value);
    }

    @PutMapping("/{id}")
    public Doctor update(@PathVariable Long id, @Valid @RequestBody Doctor value) {
        return service.update(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
