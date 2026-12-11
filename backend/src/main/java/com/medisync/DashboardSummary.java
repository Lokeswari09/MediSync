package com.medisync;

/** Point-in-time record counts used by the operations dashboard. */
public record DashboardSummary(
        long patients,
        long doctors,
        long appointments,
        long prescriptions,
        long invoices,
        long unpaidInvoices,
        long labOrders,
        long pendingLabOrders,
        long medicines,
        long beds,
        long availableBeds) {
}
