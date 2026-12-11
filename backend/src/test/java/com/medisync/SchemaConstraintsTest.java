package com.medisync;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifies that database-level constraints protect data even when callers bypass
 * the service-layer uniqueness checks.
 */
@SpringBootTest
@ActiveProfiles("test")
class SchemaConstraintsTest {

    @Autowired
    private PatientRepository patients;

    @Test
    void rejectsDuplicatePatientEmailAtDatabaseLevel() {
        Patient first = patient("schema.unique@example.com");
        Patient saved = patients.saveAndFlush(first);

        try {
            patients.saveAndFlush(patient("schema.unique@example.com"));
            throw new AssertionError("Expected duplicate patient email to be rejected");
        } catch (DataIntegrityViolationException expected) {
            // Unique constraint uk_patients_email rejected the duplicate.
        } finally {
            patients.deleteById(saved.id);
        }
    }

    private static Patient patient(String email) {
        Patient patient = new Patient();
        patient.name = "Schema Constraint Test";
        patient.email = email;
        patient.phone = "555-0199";
        patient.bloodGroup = "A+";
        return patient;
    }
}
