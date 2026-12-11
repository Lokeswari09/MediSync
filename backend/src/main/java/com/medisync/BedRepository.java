package com.medisync;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BedRepository extends JpaRepository<Bed,Long> {

    long countByStatus(BedStatus status);

    boolean existsByWardIgnoreCaseAndBedNumberIgnoreCase(String ward, String bedNumber);

    boolean existsByWardIgnoreCaseAndBedNumberIgnoreCaseAndIdNot(
        String ward, String bedNumber, Long id);
}
