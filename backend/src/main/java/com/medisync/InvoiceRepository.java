package com.medisync;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface InvoiceRepository extends JpaRepository<Invoice,Long> {

    long countByStatus(InvoiceStatus status);

    Page<Invoice> findByStatus(InvoiceStatus status, Pageable pageable);

    Page<Invoice> findByPatientId(Long patientId, Pageable pageable);

    Page<Invoice> findByDescriptionContainingIgnoreCase(String description, Pageable pageable);

    @Query("select sum(i.amount) from Invoice i where i.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") InvoiceStatus status);

    long countByPatientIdAndStatus(Long patientId, InvoiceStatus status);

    @Query("select sum(i.amount) from Invoice i where i.patientId = :patientId and i.status = :status")
    BigDecimal sumAmountByPatientIdAndStatus(
        @Param("patientId") Long patientId, @Param("status") InvoiceStatus status);

    boolean existsByPatientId(Long patientId);
}