package com.medisync;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MedicineRepository extends JpaRepository<Medicine,Long> {

    Page<Medicine> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Medicine> findByBatchIgnoreCase(String batch, Pageable pageable);

    Page<Medicine> findByQuantityLessThanEqual(Integer threshold, Pageable pageable);

    Page<Medicine> findByExpiryDateBetween(LocalDate from, LocalDate to, Pageable pageable);

    Page<Medicine> findByExpiryDateBefore(LocalDate date, Pageable pageable);

    long countByQuantityLessThanEqual(Integer threshold);

    long countByExpiryDateBetween(LocalDate from, LocalDate to);

    long countByExpiryDateBefore(LocalDate date);
}