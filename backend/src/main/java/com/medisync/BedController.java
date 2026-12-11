package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.util.List;
@RestController
@RequestMapping("/api/beds")
public class BedController {

    private final BedRepository repository;

    public BedController(BedRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Bed> list() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @GetMapping("/{id}")
    public Bed get(@PathVariable Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void validate(Bed value) {
        if (!java.util.Set.of("AVAILABLE", "OCCUPIED", "MAINTENANCE").contains(value.status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Bed create(@Valid @RequestBody Bed value) {
        validate(value);
        value.id = null;
        return repository.save(value);
    }

    @PutMapping("/{id}")
    public Bed update(@PathVariable Long id, @Valid @RequestBody Bed value) {
        get(id);
        validate(value);
        value.id = id;
        return repository.save(value);
    }
}
