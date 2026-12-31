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
    public List<WardBedSummary> wardSummaries() {
        var counts = new java.util.LinkedHashMap<String, long[]>();
        for (Object[] row : repository.countByWardAndStatus()) {
            String ward = (String) row[0];
            BedStatus status = (BedStatus) row[1];
            long count = (Long) row[2];
            long[] bucket = counts.computeIfAbsent(ward, ignored -> new long[3]);
            bucket[status.ordinal()] += count;
        }
        return counts.entrySet().stream()
            .map(entry -> {
                long[] b = entry.getValue();
                long avail = b[BedStatus.AVAILABLE.ordinal()];
                long occ = b[BedStatus.OCCUPIED.ordinal()];
                long maint = b[BedStatus.MAINTENANCE.ordinal()];
                return new WardBedSummary(entry.getKey(), avail + occ + maint, avail, occ, maint);
            })
            .toList();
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

    /**
     * Marks an available bed as occupied. Beds under maintenance cannot be occupied.
     */
    @Transactional
    public Bed occupy(Long id) {
        Bed bed = getById(id);
        if (bed.status == BedStatus.MAINTENANCE) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Beds under maintenance cannot be occupied");
        }
        if (bed.status == BedStatus.OCCUPIED) {
            return bed;
        }
        bed.status = BedStatus.OCCUPIED;
        return repository.save(bed);
    }

    /**
     * Releases an occupied bed back to available. Beds under maintenance cannot be released.
     */
    @Transactional
    public Bed release(Long id) {
        Bed bed = getById(id);
        if (bed.status == BedStatus.MAINTENANCE) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Beds under maintenance cannot be released");
        }
        if (bed.status == BedStatus.AVAILABLE) {
            return bed;
        }
        bed.status = BedStatus.AVAILABLE;
        return repository.save(bed);
    }

    /**
     * Places an available bed into maintenance. Occupied beds must be released first.
     */
    @Transactional
    public Bed startMaintenance(Long id) {
        Bed bed = getById(id);
        if (bed.status == BedStatus.OCCUPIED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Occupied beds cannot be placed under maintenance");
        }
        if (bed.status == BedStatus.MAINTENANCE) {
            return bed;
        }
        bed.status = BedStatus.MAINTENANCE;
        return repository.save(bed);
    }

    /**
     * Deletes a bed record unless it is currently occupied.
     */
    @Transactional
    public void delete(Long id) {
        Bed existing = getById(id);
        if (existing.status == BedStatus.OCCUPIED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Occupied beds cannot be deleted");
        }
        repository.delete(existing);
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
