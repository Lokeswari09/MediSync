package com.medisync;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for prescriptions issued to patients by doctors.
 */
@Service
public class PrescriptionService {

    private final PrescriptionRepository repository;
    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public PrescriptionService(
            PrescriptionRepository repository,
            PatientRepository patients,
            DoctorRepository doctors) {
        this.repository = repository;
        this.patients = patients;
        this.doctors = doctors;
    }

    @Transactional(readOnly = true)
    public List<Prescription> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Prescription> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public PrescriptionSummary summary() {
        return new PrescriptionSummary(
            repository.count(),
            repository.countByStatus(PrescriptionStatus.ACTIVE),
            repository.countByStatus(PrescriptionStatus.COMPLETED),
            repository.countByStatus(PrescriptionStatus.CANCELLED)
        );
    }

    @Transactional(readOnly = true)
    public Page<Prescription> byStatus(PrescriptionStatus status, Pageable pageable) {
        return repository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Prescription> byPatient(Long patientId, Pageable pageable) {
        if (!patients.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        return repository.findByPatientId(patientId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Prescription> byDoctor(Long doctorId, Pageable pageable) {
        if (!doctors.existsById(doctorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        return repository.findByDoctorId(doctorId, pageable);
    }

    @Transactional(readOnly = true)
    public Prescription getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Prescription not found"));
    }

    @Transactional
    public Prescription create(Prescription input) {
        validateReferences(input);
        normalize(input);
        input.id = null;
        return repository.save(input);
    }

    @Transactional
    public Prescription update(Long id, Prescription input) {
        Prescription existing = getById(id);
        if (existing.status == PrescriptionStatus.COMPLETED
                || existing.status == PrescriptionStatus.CANCELLED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Completed or cancelled prescriptions cannot be modified");
        }
        validateReferences(input);
        normalize(input);
        existing.patientId = input.patientId;
        existing.doctorId = input.doctorId;
        existing.medication = input.medication;
        existing.dosage = input.dosage;
        existing.frequency = input.frequency;
        existing.status = input.status;
        return repository.save(existing);
    }

    /**
     * Marks an active prescription as completed. Repeat calls are idempotent;
     * cancelled prescriptions cannot be completed.
     */
    @Transactional
    public Prescription complete(Long id) {
        Prescription prescription = getById(id);
        if (prescription.status == PrescriptionStatus.CANCELLED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Cancelled prescriptions cannot be completed");
        }
        if (prescription.status == PrescriptionStatus.COMPLETED) {
            return prescription;
        }
        prescription.status = PrescriptionStatus.COMPLETED;
        return repository.save(prescription);
    }

    /**
     * Cancels an active prescription. Repeat calls are idempotent; completed
     * prescriptions cannot be cancelled.
     */
    @Transactional
    public Prescription cancel(Long id) {
        Prescription prescription = getById(id);
        if (prescription.status == PrescriptionStatus.COMPLETED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Completed prescriptions cannot be cancelled");
        }
        if (prescription.status == PrescriptionStatus.CANCELLED) {
            return prescription;
        }
        prescription.status = PrescriptionStatus.CANCELLED;
        return repository.save(prescription);
    }

    private void validateReferences(Prescription prescription) {
        if (!patients.existsById(prescription.patientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown patient");
        }
        if (!doctors.existsById(prescription.doctorId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown doctor");
        }
    }

    private void normalize(Prescription prescription) {
        prescription.medication = prescription.medication.trim();
        prescription.dosage = prescription.dosage.trim();
        prescription.frequency = prescription.frequency.trim();
    }
}
