package com.medisync;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="beds")
public class Bed {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long id;
 @NotBlank @Size(max=255)
 public String ward;
 @NotBlank @Size(max=255)
 public String bedNumber;
 @NotBlank @Size(max=255)
 public String status;
}
