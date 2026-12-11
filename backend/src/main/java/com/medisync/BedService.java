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
    public BedOccupancySummary summary() {
        long total = repository.count();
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
        return repository.save(input);
    }

    @Transactional
    public Bed update(Long id, Bed input) {
        Bed existing = getById(id);
        existing.ward = input.ward.trim();
        existing.bedNumber = input.bedNumber.trim();
        existing.status = input.status;
        return repository.save(existing);
    }
}
