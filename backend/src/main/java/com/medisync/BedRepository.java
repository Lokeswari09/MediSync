package com.medisync;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BedRepository extends JpaRepository<Bed,Long> {

    long countByStatus(BedStatus status);
}