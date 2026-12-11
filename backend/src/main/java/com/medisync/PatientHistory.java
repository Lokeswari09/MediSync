package com.medisync;

import java.util.List;

/**
 * Consolidated clinical view of one patient: totals plus the most recent
 * appointments, laboratory orders and prescriptions.
 */
public record PatientHistory(
        Long patientId,
        String patientName,
        String bloodGroup,
        long appointmentCount,
        long labOrderCount,
        long prescriptionCount,
        List<Appointment> recentAppointments,
        List<LabOrder> recentLabOrders,
        List<Prescription> recentPrescriptions) {
}
