package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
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
}
