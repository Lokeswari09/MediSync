package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.util.List;
@RestController
@RequestMapping("/api/medicines")
public class MedicineController {
 private final MedicineRepository repository;
 private final PatientRepository patients;
 private final DoctorRepository doctors;
 public MedicineController(MedicineRepository repository, PatientRepository patients, DoctorRepository doctors) {
  this.repository=repository; this.patients=patients; this.doctors=doctors;
 }
 @GetMapping public List<Medicine> list() { return repository.findAll(Sort.by(Sort.Direction.DESC,"id")); }
 @GetMapping("/{id}") public Medicine get(@PathVariable Long id) { return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); }
 private void validate(Medicine value) {  }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Medicine create(@Valid @RequestBody Medicine value) { validate(value); value.id=null; return repository.save(value); }
 @PutMapping("/{id}") public Medicine update(@PathVariable Long id,@Valid @RequestBody Medicine value) { get(id); validate(value); value.id=id; return repository.save(value); }
}
