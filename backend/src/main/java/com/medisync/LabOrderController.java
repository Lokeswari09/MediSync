package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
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
}
