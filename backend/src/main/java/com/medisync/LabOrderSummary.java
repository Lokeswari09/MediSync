package com.medisync;

/** Laboratory workload by processing state. */
public record LabOrderSummary(long total, long pending, long completed) {
}
