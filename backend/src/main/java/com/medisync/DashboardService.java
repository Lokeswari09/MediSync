package com.medisync;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Aggregates module counts so the frontend can render the overview with one request.
 */
@Service
public class DashboardService {

    private final PatientRepository patients;
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final PrescriptionRepository prescriptions;
    private final InvoiceRepository invoices;
    private final LabOrderRepository labOrders;
    private final MedicineRepository medicines;
    private final BedRepository beds;

    public DashboardService(
            PatientRepository patients,
            DoctorRepository doctors,
            AppointmentRepository appointments,
            PrescriptionRepository prescriptions,
            InvoiceRepository invoices,
            LabOrderRepository labOrders,
            MedicineRepository medicines,
            BedRepository beds) {
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
        this.prescriptions = prescriptions;
        this.invoices = invoices;
        this.labOrders = labOrders;
        this.medicines = medicines;
        this.beds = beds;
    }

    @Transactional(readOnly = true)
    public DashboardSummary summary() {
        LocalDate today = LocalDate.now();
        return new DashboardSummary(
            patients.count(),
            doctors.count(),
            appointments.count(),
            appointments.countByStatus(AppointmentStatus.SCHEDULED),
            prescriptions.count(),
            invoices.count(),
            invoices.countByStatus(InvoiceStatus.UNPAID),
            labOrders.count(),
            labOrders.countByStatus(LabOrderStatus.PENDING),
            medicines.count(),
            medicines.countByQuantityLessThanEqual(10),
            medicines.countByExpiryDateBefore(today),
            beds.count(),
            beds.countByStatus(BedStatus.AVAILABLE)
        );
    }
}
