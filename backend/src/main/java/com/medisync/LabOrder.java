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
import jakarta.validation.constraints.Size;

@Entity
@Table(
    name = "lab_orders",
    indexes = {
        @Index(name = "idx_lab_orders_patient", columnList = "patient_id"),
        @Index(name = "idx_lab_orders_status", columnList = "status")
    })
public class LabOrder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotNull
    @Positive
    public Long patientId;

    @NotBlank
    @Size(max = 255)
    public String testName;

    @NotNull
    @Enumerated(EnumType.STRING)
    public LabOrderStatus status;

    @Size(max = 255)
    public String result;
}
