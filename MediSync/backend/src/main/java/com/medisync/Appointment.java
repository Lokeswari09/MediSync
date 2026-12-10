package com.medisync;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="appointments")
public class Appointment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long id;
 @NotNull @Positive
 public Long patientId;
 @NotNull @Positive
 public Long doctorId;
 @NotNull
 public LocalDateTime scheduledAt;
 @NotBlank @Size(max=255)
 public String status;
 @NotBlank @Size(max=255)
 public String reason;
}
