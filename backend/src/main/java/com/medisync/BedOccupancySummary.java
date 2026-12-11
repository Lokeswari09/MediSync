package com.medisync;

/** Current inpatient capacity snapshot. */
public record BedOccupancySummary(
        long total,
        long available,
        long occupied,
        long maintenance,
        double occupancyRate) {
}
