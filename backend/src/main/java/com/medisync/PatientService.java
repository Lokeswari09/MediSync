package com.medisync;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for managing patient records.
 */
@Service
public class PatientService {

    private static final Set<String> VALID_BLOOD_GROUPS =
        Set.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    private final PatientRepository repository;

    public PatientService(PatientRepository repository) {
        this.repository = repository;
    }

    public List<Patient> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Patient> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Patient> search(String query, Pageable pageable) {
        String term = query == null ? "" : query.trim();
        return repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
            term, term, term, pageable);
    }

    public Patient getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
    }

    @Transactional
    public Patient create(Patient input) {
        normalize(input);
        validateBloodGroup(input.bloodGroup);
        ensureUniqueEmail(input.email, null);
        input.id = null;
        return repository.save(input);
    }

    @Transactional
    public Patient update(Long id, Patient input) {
        Patient existing = getById(id);
        normalize(input);
        validateBloodGroup(input.bloodGroup);
        ensureUniqueEmail(input.email, id);
        existing.name = input.name;
        existing.email = input.email;
        existing.phone = input.phone;
        existing.bloodGroup = input.bloodGroup;
        return repository.save(existing);
    }

    private void normalize(Patient patient) {
        patient.name = patient.name.trim();
        patient.email = patient.email.trim().toLowerCase(Locale.ROOT);
        patient.phone = patient.phone.trim();
        patient.bloodGroup = patient.bloodGroup.trim().toUpperCase(Locale.ROOT);
    }

    private void validateBloodGroup(String bloodGroup) {
        if (!VALID_BLOOD_GROUPS.contains(bloodGroup)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Blood group must be one of A+, A-, B+, B-, AB+, AB-, O+, O-");
        }
    }

    private void ensureUniqueEmail(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(other -> {
            if (currentId == null || !other.id.equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Patient email already exists");
            }
        });
    }
}
