package com.medisync;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="medicines")
public class Medicine {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long id;
 @NotBlank @Size(max=255)
 public String name;
 @NotBlank @Size(max=255)
 public String batch;
 @NotNull @PositiveOrZero
 public Integer quantity;
 @NotNull
 public LocalDate expiryDate;
 @NotNull @PositiveOrZero
 public BigDecimal unitPrice;
}
