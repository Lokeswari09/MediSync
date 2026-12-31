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
 * Business logic for laboratory orders and results.
 */
@Service
public class LabOrderService {

    private final LabOrderRepository repository;
    private final PatientRepository patients;

    public LabOrderService(LabOrderRepository repository, PatientRepository patients) {
        this.repository = repository;
        this.patients = patients;
    }

    @Transactional(readOnly = true)
    public List<LabOrder> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<LabOrder> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public LabOrderSummary summary() {
        return new LabOrderSummary(
            repository.count(),
            repository.countByStatus(LabOrderStatus.PENDING),
            repository.countByStatus(LabOrderStatus.COMPLETED)
        );
    }

    @Transactional(readOnly = true)
    public Page<LabOrder> byStatus(LabOrderStatus status, Pageable pageable) {
        return repository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<LabOrder> search(String query, Pageable pageable) {
        String term = query == null ? "" : query.trim();
        return repository.findByTestNameContainingIgnoreCaseOrResultContainingIgnoreCase(
            term, term, pageable);
    }

    @Transactional(readOnly = true)
    public Page<LabOrder> byPatient(Long patientId, Pageable pageable) {
        if (!patients.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        return repository.findByPatientId(patientId, pageable);
    }

    @Transactional(readOnly = true)
    public LabOrder getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab order not found"));
    }

    @Transactional
    public LabOrder create(LabOrder input) {
        validatePatient(input);
        validateResultForStatus(input);
        input.id = null;
        input.testName = input.testName.trim();
        if (input.result != null) {
            input.result = input.result.trim();
        }
        return repository.save(input);
    }

    @Transactional
    public LabOrder update(Long id, LabOrder input) {
        LabOrder existing = getById(id);
        if (existing.status == LabOrderStatus.COMPLETED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Completed lab orders cannot be modified");
        }
        validatePatient(input);
        validateResultForStatus(input);
        existing.patientId = input.patientId;
        existing.testName = input.testName.trim();
        existing.status = input.status;
        existing.result = input.result == null ? null : input.result.trim();
        return repository.save(existing);
    }

    private void validatePatient(LabOrder order) {
        if (!patients.existsById(order.patientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown patient");
        }
    }

    /**
     * A completed order must carry its result; pending orders may omit it.
     */
    private void validateResultForStatus(LabOrder order) {
        if (order.status == LabOrderStatus.COMPLETED
                && (order.result == null || order.result.isBlank())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Completed lab orders require a result");
        }
    }

    /**
     * Completes a pending order with its result. Completed orders are immutable.
     */
    @Transactional
    public LabOrder complete(Long id, String result) {
        LabOrder order = getById(id);
        if (order.status == LabOrderStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lab order is already completed");
        }
        if (result == null || result.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Result is required");
        }
        order.result = result.trim();
        order.status = LabOrderStatus.COMPLETED;
        return repository.save(order);
    }
}
