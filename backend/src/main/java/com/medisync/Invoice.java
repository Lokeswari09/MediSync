package com.medisync;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Entity
@Table(
    name = "invoices",
    indexes = {
        @Index(name = "idx_invoices_patient", columnList = "patient_id"),
        @Index(name = "idx_invoices_status", columnList = "status")
    })
public class Invoice extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotNull
    @Positive
    public Long patientId;

    @NotBlank
    @Size(max = 255)
    public String description;

    @NotNull
    @PositiveOrZero
    public BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    public InvoiceStatus status;
}
