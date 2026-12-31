package com.medisync;

/** Per-ward bed capacity and status breakdown. */
public record WardBedSummary(
        String ward,
        long total,
        long available,
        long occupied,
        long maintenance) {
}
