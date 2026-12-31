package com.medisync;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/** Request payload for rescheduling an active appointment. */
public record RescheduleRequest(@NotNull LocalDateTime scheduledAt) {
}
