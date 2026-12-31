package com.medisync;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
public interface BedRepository extends JpaRepository<Bed,Long> {

    @Query("select b.ward, b.status, count(b) from Bed b group by b.ward, b.status order by b.ward asc")
    List<Object[]> countByWardAndStatus();

    long countByStatus(BedStatus status);

    org.springframework.data.domain.Page<Bed> findByStatus(
        BedStatus status, org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<Bed> findByWardIgnoreCase(
        String ward, org.springframework.data.domain.Pageable pageable);

    boolean existsByWardIgnoreCaseAndBedNumberIgnoreCase(String ward, String bedNumber);

    boolean existsByWardIgnoreCaseAndBedNumberIgnoreCaseAndIdNot(
        String ward, String bedNumber, Long id);
}
