package com.medisync;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="lab_orders")
public class LabOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long id;
 @NotNull @Positive
 public Long patientId;
 @NotBlank @Size(max=255)
 public String testName;
 @NotBlank @Size(max=255)
 public String status;
 @Size(max=255)
 public String result;
}
