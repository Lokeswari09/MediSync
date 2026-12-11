package com.medisync;

import jakarta.validation.constraints.NotNull;

/** Relative stock change applied to a medicine batch. */
public record StockAdjustment(@NotNull Integer delta) {
}
