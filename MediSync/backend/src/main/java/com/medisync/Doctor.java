package com.medisync;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
import java.math.BigDecimal;
@Entity
@Table(name="doctors")
public class Doctor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 public Long id;
 @NotBlank @Size(max=255)
 public String name;
 @NotBlank @Size(max=255)
 public String specialty;
 @NotBlank @Size(max=255) @Email
 public String email;
 @NotBlank @Size(max=255)
 public String phone;
}
