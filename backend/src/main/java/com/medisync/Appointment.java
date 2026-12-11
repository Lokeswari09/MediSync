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
import java.time.LocalDateTime;

@Entity
@Table(
    name = "appointments",
    indexes = {
        @Index(name = "idx_appointments_doctor_time", columnList = "doctor_id, scheduled_at"),
        @Index(name = "idx_appointments_patient", columnList = "patient_id")
    })
public class Appointment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotNull
    @Positive
    public Long patientId;

    @NotNull
    @Positive
    public Long doctorId;

    @NotNull
    public LocalDateTime scheduledAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    public AppointmentStatus status;

    @NotBlank
    @Size(max = 255)
    public String reason;
}
