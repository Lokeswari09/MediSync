package com.medisync;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LabOrderRepository extends JpaRepository<LabOrder,Long> {

    long countByStatus(LabOrderStatus status);
}