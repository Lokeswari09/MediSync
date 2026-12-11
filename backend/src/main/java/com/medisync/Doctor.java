package com.medisync;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(
    name = "doctors",
    uniqueConstraints = @UniqueConstraint(name = "uk_doctors_email", columnNames = "email"),
    indexes = @Index(name = "idx_doctors_specialty", columnList = "specialty"))
public class Doctor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank
    @Size(max = 255)
    public String name;

    @NotBlank
    @Size(max = 255)
    public String specialty;

    @NotBlank
    @Size(max = 255)
    @Email
    public String email;

    @NotBlank
    @Size(max = 255)
    public String phone;
}
