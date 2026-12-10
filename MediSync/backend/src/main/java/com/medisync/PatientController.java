package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.util.List;
@RestController
@RequestMapping("/api/patients")
public class PatientController {
 private final PatientRepository repository;
 private final PatientRepository patients;
 private final DoctorRepository doctors;
 public PatientController(PatientRepository repository, PatientRepository patients, DoctorRepository doctors) {
  this.repository=repository; this.patients=patients; this.doctors=doctors;
 }
 @GetMapping public List<Patient> list() { return repository.findAll(Sort.by(Sort.Direction.DESC,"id")); }
 @GetMapping("/{id}") public Patient get(@PathVariable Long id) { return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); }
 private void validate(Patient value) {  }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Patient create(@Valid @RequestBody Patient value) { validate(value); value.id=null; return repository.save(value); }
 @PutMapping("/{id}") public Patient update(@PathVariable Long id,@Valid @RequestBody Patient value) { get(id); validate(value); value.id=id; return repository.save(value); }
}
