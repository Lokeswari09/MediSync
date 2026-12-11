package com.medisync;

import java.math.BigDecimal;

/** Aggregated billing position across all invoices. */
public record InvoiceSummary(
        BigDecimal unpaidTotal,
        BigDecimal paidTotal,
        long unpaidCount,
        long paidCount,
        long voidCount) {
}
