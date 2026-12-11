package com.medisync;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Sort;
import java.util.List;
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentRepository repository;
    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public AppointmentController(
            AppointmentRepository repository,
            PatientRepository patients,
            DoctorRepository doctors) {
        this.repository = repository;
        this.patients = patients;
        this.doctors = doctors;
    }

    @GetMapping
    public List<Appointment> list() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @GetMapping("/{id}")
    public Appointment get(@PathVariable Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void validate(Appointment value) {
        if (!patients.existsById(value.patientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown patient");
        }
        if (!doctors.existsById(value.doctorId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown doctor");
        }
        if (!java.util.Set.of("SCHEDULED", "COMPLETED", "CANCELLED").contains(value.status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment create(@Valid @RequestBody Appointment value) {
        validate(value);
        value.id = null;
        return repository.save(value);
    }

    @PutMapping("/{id}")
    public Appointment update(@PathVariable Long id, @Valid @RequestBody Appointment value) {
        get(id);
        validate(value);
        value.id = id;
        return repository.save(value);
    }
}
