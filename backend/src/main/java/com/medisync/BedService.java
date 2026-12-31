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
 * Business logic for inpatient bed management.
 */
@Service
public class BedService {

    private final BedRepository repository;

    public BedService(BedRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Bed> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Bed> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Bed> byStatus(BedStatus status, Pageable pageable) {
        return repository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Bed> byWard(String ward, Pageable pageable) {
        if (ward == null || ward.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ward is required");
        }
        return repository.findByWardIgnoreCase(ward.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public BedOccupancySummary summary() {        long total = repository.count();
        long available = repository.countByStatus(BedStatus.AVAILABLE);
        long occupied = repository.countByStatus(BedStatus.OCCUPIED);
        long maintenance = repository.countByStatus(BedStatus.MAINTENANCE);
        double rate = total == 0 ? 0.0 : Math.round(occupied * 1000.0 / total) / 10.0;
        return new BedOccupancySummary(total, available, occupied, maintenance, rate);
    }

    @Transactional(readOnly = true)
    public Bed getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bed not found"));
    }

    @Transactional
    public Bed create(Bed input) {
        input.id = null;
        normalize(input);
        ensureUniqueBed(input.ward, input.bedNumber, null);
        return repository.save(input);
    }

    @Transactional
    public Bed update(Long id, Bed input) {
        Bed existing = getById(id);
        normalize(input);
        ensureUniqueBed(input.ward, input.bedNumber, id);
        existing.ward = input.ward;
        existing.bedNumber = input.bedNumber;
        existing.status = input.status;
        return repository.save(existing);
    }

    private void normalize(Bed bed) {
        bed.ward = bed.ward.trim();
        bed.bedNumber = bed.bedNumber.trim();
    }

    /**
     * Converts the database unique constraint into a readable conflict before the
     * insert/update reaches the database.
     */
    private void ensureUniqueBed(String ward, String bedNumber, Long currentId) {
        boolean taken = currentId == null
            ? repository.existsByWardIgnoreCaseAndBedNumberIgnoreCase(ward, bedNumber)
            : repository.existsByWardIgnoreCaseAndBedNumberIgnoreCaseAndIdNot(
                ward, bedNumber, currentId);
        if (taken) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Bed already exists in this ward");
        }
    }
}
