package com.medisync;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="invoices")
public class Invoice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long id;
 @NotNull @Positive
 public Long patientId;
 @NotBlank @Size(max=255)
 public String description;
 @NotNull @PositiveOrZero
 public BigDecimal amount;
 @NotBlank @Size(max=255)
 public String status;
}
