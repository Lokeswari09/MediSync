package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.util.List;
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
 private final DoctorRepository repository;
 private final PatientRepository patients;
 private final DoctorRepository doctors;
 public DoctorController(DoctorRepository repository, PatientRepository patients, DoctorRepository doctors) {
  this.repository=repository; this.patients=patients; this.doctors=doctors;
 }
 @GetMapping public List<Doctor> list() { return repository.findAll(Sort.by(Sort.Direction.DESC,"id")); }
 @GetMapping("/{id}") public Doctor get(@PathVariable Long id) { return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); }
 private void validate(Doctor value) {  }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Doctor create(@Valid @RequestBody Doctor value) { validate(value); value.id=null; return repository.save(value); }
 @PutMapping("/{id}") public Doctor update(@PathVariable Long id,@Valid @RequestBody Doctor value) { get(id); validate(value); value.id=id; return repository.save(value); }
}
