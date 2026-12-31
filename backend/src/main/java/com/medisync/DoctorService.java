package com.medisync;

import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for managing doctor profiles.
 */
@Service
public class DoctorService {

    private final DoctorRepository repository;
    private final AppointmentRepository appointments;
    private final PrescriptionRepository prescriptions;

    public DoctorService(
            DoctorRepository repository,
            AppointmentRepository appointments,
            PrescriptionRepository prescriptions) {
        this.repository = repository;
        this.appointments = appointments;
        this.prescriptions = prescriptions;
    }

    public List<Doctor> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Doctor> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Doctor> search(String query, Pageable pageable) {
        String term = query == null ? "" : query.trim();
        return repository.findByNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCaseOrEmailContainingIgnoreCase(
            term, term, term, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Doctor> bySpecialty(String specialty, Pageable pageable) {
        if (specialty == null || specialty.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Specialty is required");
        }
        return repository.findBySpecialtyIgnoreCase(specialty.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public DoctorSummary summary() {
        var bySpecialty = new java.util.LinkedHashMap<String, Long>();
        for (Object[] row : repository.countBySpecialty()) {
            bySpecialty.put((String) row[0], (Long) row[1]);
        }
        return new DoctorSummary(repository.count(), bySpecialty);
    }

    public Doctor getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    @Transactional
    public Doctor create(Doctor input) {
        normalize(input);
        ensureUniqueEmail(input.email, null);
        input.id = null;
        return repository.save(input);
    }

    @Transactional
    public Doctor update(Long id, Doctor input) {
        Doctor existing = getById(id);
        normalize(input);
        ensureUniqueEmail(input.email, id);
        existing.name = input.name;
        existing.specialty = input.specialty;
        existing.email = input.email;
        existing.phone = input.phone;
        return repository.save(existing);
    }

    /**
     * Deletes a doctor profile when no appointments or prescriptions reference it.
     */
    @Transactional
    public void delete(Long id) {
        Doctor existing = getById(id);
        if (appointments.existsByDoctorId(id) || prescriptions.existsByDoctorId(id)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Doctor has linked appointments or prescriptions");
        }
        repository.delete(existing);
    }

    private void normalize(Doctor doctor) {
        doctor.name = doctor.name.trim();
        doctor.specialty = doctor.specialty.trim();
        doctor.email = doctor.email.trim().toLowerCase(Locale.ROOT);
        doctor.phone = doctor.phone.trim();
    }

    private void ensureUniqueEmail(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(other -> {
            if (currentId == null || !other.id.equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor email already exists");
            }
        });
    }
}
