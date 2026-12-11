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
    public Medicine update(Long id, Medicine input) {
        Medicine existing = getById(id);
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
}
