package com.medisync;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(
    name = "beds",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_beds_ward_number",
        columnNames = {"ward", "bed_number"}),
    indexes = @Index(name = "idx_beds_status", columnList = "status"))
public class Bed extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank
    @Size(max = 255)
    public String ward;

    @NotBlank
    @Size(max = 255)
    public String bedNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    public BedStatus status;
}
