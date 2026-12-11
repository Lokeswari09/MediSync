package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class PrescriptionRepositoryTest {

    @Autowired
    private PrescriptionRepository prescriptions;

    @Test
    void persistsPrescriptionsAndCountsByStatus() {
        Prescription active = prescription(90210L, 90211L, PrescriptionStatus.ACTIVE);
        Prescription completed = prescription(90210L, 90211L, PrescriptionStatus.COMPLETED);
        Prescription savedActive = prescriptions.saveAndFlush(active);
        Prescription savedCompleted = prescriptions.saveAndFlush(completed);

        try {
            assertThat(prescriptions.findById(savedActive.id))
                .get()
                .extracting(row -> row.status)
                .isEqualTo(PrescriptionStatus.ACTIVE);
            assertThat(prescriptions.findByPatientId(90210L, PageRequest.of(0, 10)).getTotalElements())
                .isGreaterThanOrEqualTo(2);
            assertThat(prescriptions.countByStatus(PrescriptionStatus.ACTIVE))
                .isGreaterThanOrEqualTo(1);
        } finally {
            prescriptions.deleteById(savedActive.id);
            prescriptions.deleteById(savedCompleted.id);
        }
    }

    private static Prescription prescription(long patientId, long doctorId, PrescriptionStatus status) {
        Prescription prescription = new Prescription();
        prescription.patientId = patientId;
        prescription.doctorId = doctorId;
        prescription.medication = "Amoxicillin";
        prescription.dosage = "500 mg";
        prescription.frequency = "Three times daily";
        prescription.status = status;
        return prescription;
    }
}
