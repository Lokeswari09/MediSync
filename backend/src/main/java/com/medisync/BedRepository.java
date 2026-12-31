package com.medisync;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BedRepository extends JpaRepository<Bed,Long> {

    long countByStatus(BedStatus status);

    org.springframework.data.domain.Page<Bed> findByStatus(
        BedStatus status, org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<Bed> findByWardIgnoreCase(
        String ward, org.springframework.data.domain.Pageable pageable);

    boolean existsByWardIgnoreCaseAndBedNumberIgnoreCase(String ward, String bedNumber);

    boolean existsByWardIgnoreCaseAndBedNumberIgnoreCaseAndIdNot(
        String ward, String bedNumber, Long id);
}
