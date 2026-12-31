package com.medisync;

import java.util.List;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for patient invoices.
 */
@Service
public class InvoiceService {

    private final InvoiceRepository repository;
    private final PatientRepository patients;

    public InvoiceService(InvoiceRepository repository, PatientRepository patients) {
        this.repository = repository;
        this.patients = patients;
    }

    @Transactional(readOnly = true)
    public List<Invoice> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Invoice> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Invoice> byStatus(InvoiceStatus status, Pageable pageable) {
        return repository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Invoice> search(String query, Pageable pageable) {
        return repository.findByDescriptionContainingIgnoreCase(
            query == null ? "" : query.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Invoice> byPatient(Long patientId, Pageable pageable) {
        if (!patients.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        return repository.findByPatientId(patientId, pageable);
    }

    @Transactional(readOnly = true)
    public InvoiceSummary summary() {        return new InvoiceSummary(
            zeroIfNull(repository.sumAmountByStatus(InvoiceStatus.UNPAID)),
            zeroIfNull(repository.sumAmountByStatus(InvoiceStatus.PAID)),
            repository.countByStatus(InvoiceStatus.UNPAID),
            repository.countByStatus(InvoiceStatus.PAID),
            repository.countByStatus(InvoiceStatus.VOID)
        );
    }

    @Transactional(readOnly = true)
    public InvoiceSummary patientSummary(Long patientId) {
        if (!patients.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        return new InvoiceSummary(
            zeroIfNull(repository.sumAmountByPatientIdAndStatus(patientId, InvoiceStatus.UNPAID)),
            zeroIfNull(repository.sumAmountByPatientIdAndStatus(patientId, InvoiceStatus.PAID)),
            repository.countByPatientIdAndStatus(patientId, InvoiceStatus.UNPAID),
            repository.countByPatientIdAndStatus(patientId, InvoiceStatus.PAID),
            repository.countByPatientIdAndStatus(patientId, InvoiceStatus.VOID)
        );
    }

    private static BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    /**
     * Marks an unpaid invoice as paid. Paying an already-paid invoice is idempotent,
     * while void invoices cannot be collected.
     */
    @Transactional
    public Invoice pay(Long id) {
        Invoice invoice = getById(id);
        if (invoice.status == InvoiceStatus.VOID) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Void invoices cannot be paid");
        }
        if (invoice.status == InvoiceStatus.PAID) {
            return invoice;
        }
        invoice.status = InvoiceStatus.PAID;
        return repository.save(invoice);
    }

    /**
     * Marks an unpaid invoice as void. Voiding an already-void invoice is idempotent,
     * while paid invoices cannot be voided.
     */
    @Transactional
    public Invoice voidInvoice(Long id) {
        Invoice invoice = getById(id);
        if (invoice.status == InvoiceStatus.PAID) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Paid invoices cannot be voided");
        }
        if (invoice.status == InvoiceStatus.VOID) {
            return invoice;
        }
        invoice.status = InvoiceStatus.VOID;
        return repository.save(invoice);
    }

    @Transactional(readOnly = true)
    public Invoice getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));
    }

    @Transactional
    public Invoice create(Invoice input) {
        validatePatient(input);
        input.id = null;
        input.description = input.description.trim();
        return repository.save(input);
    }

    @Transactional
    public Invoice update(Long id, Invoice input) {
        Invoice existing = getById(id);
        if (existing.status == InvoiceStatus.PAID || existing.status == InvoiceStatus.VOID) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Paid or void invoices cannot be modified");
        }
        validatePatient(input);
        existing.patientId = input.patientId;
        existing.description = input.description.trim();
        existing.amount = input.amount;
        existing.status = input.status;
        return repository.save(existing);
    }

    private void validatePatient(Invoice invoice) {
        if (!patients.existsById(invoice.patientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown patient");
        }
    }
}
