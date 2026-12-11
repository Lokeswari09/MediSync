package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.util.List;
@RestController
@RequestMapping("/api/lab-orders")
public class LabOrderController {

    private final LabOrderRepository repository;
    private final PatientRepository patients;

    public LabOrderController(LabOrderRepository repository, PatientRepository patients) {
        this.repository = repository;
        this.patients = patients;
    }

    @GetMapping
    public List<LabOrder> list() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @GetMapping("/{id}")
    public LabOrder get(@PathVariable Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void validate(LabOrder value) {
        if (!patients.existsById(value.patientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown patient");
        }
        if (!java.util.Set.of("PENDING", "COMPLETED").contains(value.status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LabOrder create(@Valid @RequestBody LabOrder value) {
        validate(value);
        value.id = null;
        return repository.save(value);
    }

    @PutMapping("/{id}")
    public LabOrder update(@PathVariable Long id, @Valid @RequestBody LabOrder value) {
        get(id);
        validate(value);
        value.id = id;
        return repository.save(value);
    }
}
