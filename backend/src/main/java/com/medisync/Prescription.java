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
    name = "prescriptions",
    indexes = {
        @Index(name = "idx_prescriptions_patient", columnList = "patient_id"),
        @Index(name = "idx_prescriptions_doctor", columnList = "doctor_id"),
        @Index(name = "idx_prescriptions_status", columnList = "status")
    })
public class Prescription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotNull
    @Positive
    public Long patientId;

    @NotNull
    @Positive
    public Long doctorId;

    @NotBlank
    @Size(max = 255)
    public String medication;

    @NotBlank
    @Size(max = 100)
    public String dosage;

    @NotBlank
    @Size(max = 100)
    public String frequency;

    @NotNull
    @Enumerated(EnumType.STRING)
    public PrescriptionStatus status;
}
