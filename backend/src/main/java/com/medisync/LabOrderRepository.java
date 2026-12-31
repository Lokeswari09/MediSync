package com.medisync;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LabOrderRepository extends JpaRepository<LabOrder,Long> {

    long countByStatus(LabOrderStatus status);

    org.springframework.data.domain.Page<LabOrder> findByStatus(
        LabOrderStatus status, org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<LabOrder> findByPatientId(
        Long patientId, org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<LabOrder> findByTestNameContainingIgnoreCaseOrResultContainingIgnoreCase(
        String testName, String result, org.springframework.data.domain.Pageable pageable);

    boolean existsByPatientId(Long patientId);
}