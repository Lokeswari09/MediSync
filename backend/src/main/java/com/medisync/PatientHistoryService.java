package com.medisync;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Builds a patient-centric clinical timeline from the per-module repositories.
 */
@Service
public class PatientHistoryService {

    private static final int RECENT_LIMIT = 5;

    private final PatientRepository patients;
    private final AppointmentRepository appointments;
    private final LabOrderRepository labOrders;
    private final PrescriptionRepository prescriptions;

    public PatientHistoryService(
            PatientRepository patients,
            AppointmentRepository appointments,
            LabOrderRepository labOrders,
            PrescriptionRepository prescriptions) {
        this.patients = patients;
        this.appointments = appointments;
        this.labOrders = labOrders;
        this.prescriptions = prescriptions;
    }

    @Transactional(readOnly = true)
    public PatientHistory history(Long patientId) {
        Patient patient = patients.findById(patientId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient not found"));

        var recentAppointments = appointments.findByPatientId(
            patientId,
            PageRequest.of(0, RECENT_LIMIT, Sort.by(Sort.Direction.DESC, "scheduledAt")));
        var recentLabOrders = labOrders.findByPatientId(
            patientId,
            PageRequest.of(0, RECENT_LIMIT, Sort.by(Sort.Direction.DESC, "createdAt")));
        var recentPrescriptions = prescriptions.findByPatientId(
            patientId,
            PageRequest.of(0, RECENT_LIMIT, Sort.by(Sort.Direction.DESC, "createdAt")));

        return new PatientHistory(
            patient.id,
            patient.name,
            patient.bloodGroup,
            recentAppointments.getTotalElements(),
            recentLabOrders.getTotalElements(),
            recentPrescriptions.getTotalElements(),
            recentAppointments.getContent(),
            recentLabOrders.getContent(),
            recentPrescriptions.getContent()
        );
    }
}
