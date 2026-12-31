package com.medisync;

import java.util.List;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for the pharmacy medicine catalogue.
 */
@Service
public class MedicineService {

    private final MedicineRepository repository;

    public MedicineService(MedicineRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Medicine> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Medicine> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Medicine> search(String query, Pageable pageable) {
        return repository.findByNameContainingIgnoreCase(query == null ? "" : query.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Medicine> byBatch(String batch, Pageable pageable) {
        if (batch == null || batch.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Batch is required");
        }
        return repository.findByBatchIgnoreCase(batch.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Medicine> lowStock(int threshold, Pageable pageable) {
        if (threshold < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Threshold cannot be negative");
        }
        return repository.findByQuantityLessThanEqual(threshold, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Medicine> expiringSoon(int days, Pageable pageable) {
        if (days < 1 || days > 365) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Days must be between 1 and 365");
        }
        LocalDate today = LocalDate.now();
        return repository.findByExpiryDateBetween(today, today.plusDays(days), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Medicine> expired(Pageable pageable) {
        return repository.findByExpiryDateBefore(LocalDate.now(), pageable);
    }

    @Transactional(readOnly = true)
    public MedicineInventorySummary summary() {
        LocalDate today = LocalDate.now();
        return new MedicineInventorySummary(
            repository.count(),
            repository.countByQuantityLessThanEqual(10),
            repository.countByExpiryDateBetween(today, today.plusDays(30)),
            repository.countByExpiryDateBefore(today)
        );
    }

    @Transactional(readOnly = true)
    public Medicine getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));
    }

    @Transactional
    public Medicine create(Medicine input) {
        input.id = null;
        normalize(input);
        return repository.save(input);
    }

    @Transactional
    public Medicine update(Long id, Medicine input) {        Medicine existing = getById(id);
        existing.name = input.name;
        existing.batch = input.batch;
        existing.quantity = input.quantity;
        existing.expiryDate = input.expiryDate;
        existing.unitPrice = input.unitPrice;
        normalize(existing);
        return repository.save(existing);
    }

    private void normalize(Medicine medicine) {
        medicine.name = medicine.name.trim();
        medicine.batch = medicine.batch.trim();
    }

    /**
     * Applies a signed stock delta atomically and refuses to create negative stock.
     */
    @Transactional
    public Medicine adjustStock(Long id, int delta) {
        if (delta == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock adjustment cannot be zero");
        }
        Medicine medicine = getById(id);
        if (delta < 0 && medicine.expiryDate != null
                && medicine.expiryDate.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Cannot dispense from an expired medicine batch");
        }
        long next = (long) medicine.quantity + delta;
        if (next < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Adjustment would make stock negative");
        }
        medicine.quantity = (int) next;
        return repository.save(medicine);
    }

    /**
     * Deletes a medicine batch only when its stock quantity is zero.
     */
    @Transactional
    public void delete(Long id) {
        Medicine existing = getById(id);
        if (existing.quantity != null && existing.quantity > 0) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Cannot delete medicine with remaining stock");
        }
        repository.delete(existing);
    }
}
