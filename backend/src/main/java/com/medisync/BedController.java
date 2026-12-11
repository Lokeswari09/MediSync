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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Bed create(@Valid @RequestBody Bed value) {
        value.id = null;
        return repository.save(value);
    }

    @PutMapping("/{id}")
    public Bed update(@PathVariable Long id, @Valid @RequestBody Bed value) {
        get(id);
        value.id = id;
        return repository.save(value);
    }
}
