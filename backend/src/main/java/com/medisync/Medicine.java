package com.medisync;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "medicines",
    indexes = {
        @Index(name = "idx_medicines_name", columnList = "name"),
        @Index(name = "idx_medicines_expiry", columnList = "expiry_date")
    })
public class Medicine extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank
    @Size(max = 255)
    public String name;

    @NotBlank
    @Size(max = 255)
    public String batch;

    @NotNull
    @PositiveOrZero
    public Integer quantity;

    @NotNull
    public LocalDate expiryDate;

    @NotNull
    @PositiveOrZero
    public BigDecimal unitPrice;
}
