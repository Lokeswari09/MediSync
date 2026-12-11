package com.medisync;

/** Point-in-time record counts used by the operations dashboard. */
public record DashboardSummary(
        long patients,
        long doctors,
        long appointments,
        long invoices,
        long labOrders,
        long medicines,
        long beds) {
}
