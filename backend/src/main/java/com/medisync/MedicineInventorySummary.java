package com.medisync;

/** Inventory health counters for the pharmacy dashboard. */
public record MedicineInventorySummary(
        long total,
        long lowStock,
        long expiringSoon,
        long expired) {
}
