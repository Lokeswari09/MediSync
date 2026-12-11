package com.medisync;

/** Aggregate counts of prescriptions by lifecycle state. */
public record PrescriptionSummary(
        long total,
        long active,
        long completed,
        long cancelled) {
}
