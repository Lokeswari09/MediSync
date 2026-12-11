package com.medisync;

import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for appointment scheduling and updates.
 */
@Service
public class AppointmentService {

    private static final Set<String> VALID_STATUSES = Set.of("SCHEDULED", "COMPLETED", "CANCELLED");

    private final AppointmentRepository repository;
    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public AppointmentService(
            AppointmentRepository repository,
            PatientRepository patients,
            DoctorRepository doctors) {
        this.repository = repository;
        this.patients = patients;
        this.doctors = doctors;
    }

    public List<Appointment> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    public Appointment getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    @Transactional
    public Appointment create(Appointment input) {
        validateReferencesAndStatus(input);
        input.id = null;
        input.reason = input.reason.trim();
        return repository.save(input);
    }

    @Transactional
    public Appointment update(Long id, Appointment input) {
        Appointment existing = getById(id);
        validateReferencesAndStatus(input);
        existing.patientId = input.patientId;
        existing.doctorId = input.doctorId;
        existing.scheduledAt = input.scheduledAt;
        existing.status = input.status;
        existing.reason = input.reason.trim();
        return repository.save(existing);
    }

    private void validateReferencesAndStatus(Appointment value) {
        if (!patients.existsById(value.patientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown patient");
        }
        if (!doctors.existsById(value.doctorId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown doctor");
        }
        if (!VALID_STATUSES.contains(value.status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status");
        }
    }
}
