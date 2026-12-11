package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BaseEntityTest {

    @Autowired
    private PatientRepository patientRepository;

    @Test
    void persistsAndUpdatesAuditTimestamps() {
        Patient patient = new Patient();
        patient.name = "Alice Test";
        patient.email = "alice.audit@example.com";
        patient.phone = "555-0100";
        patient.bloodGroup = "O+";

        Patient saved = patientRepository.save(patient);
        assertThat(saved.createdAt).isNotNull();
        assertThat(saved.updatedAt).isNotNull();
        assertThat(saved.updatedAt).isAfterOrEqualTo(saved.createdAt);
        assertThat(saved.version).isEqualTo(0L);

        saved.phone = "555-0101";
        Patient updated = patientRepository.save(saved);
        assertThat(updated.createdAt).isEqualTo(saved.createdAt);
        assertThat(updated.updatedAt).isAfterOrEqualTo(saved.updatedAt);
        assertThat(updated.version).isEqualTo(1L);

        patientRepository.deleteById(updated.id);
    }
}
