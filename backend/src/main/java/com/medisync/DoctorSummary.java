package com.medisync;

import java.util.Map;

/** Staffing snapshot: total doctors plus a count per specialty. */
public record DoctorSummary(
        long total,
        Map<String, Long> bySpecialty) {
}
