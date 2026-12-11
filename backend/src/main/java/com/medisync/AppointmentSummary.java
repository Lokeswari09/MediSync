package com.medisync;

/** Appointment counts grouped by lifecycle state. */
public record AppointmentSummary(
        long total,
        long scheduled,
        long completed,
        long cancelled) {
}
