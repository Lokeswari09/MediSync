package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceTest {

    @Mock
    private PrescriptionRepository repository;
    @Mock
    private PatientRepository patients;
    @Mock
    private DoctorRepository doctors;

    @InjectMocks
    private PrescriptionService service;

    @Test
    void createRejectsUnknownPatient() {
        Prescription prescription = sample();
        when(patients.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(prescription))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createRejectsUnknownDoctor() {
        Prescription prescription = sample();
        when(patients.existsById(1L)).thenReturn(true);
        when(doctors.existsById(2L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(prescription))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createTrimsTextAndClearsId() {
        Prescription prescription = sample();
        prescription.id = 5L;
        prescription.medication = "  Ibuprofen  ";
        prescription.dosage = " 200 mg ";
        prescription.frequency = " As needed ";
        when(patients.existsById(1L)).thenReturn(true);
        when(doctors.existsById(2L)).thenReturn(true);
        when(repository.save(any(Prescription.class))).thenAnswer(inv -> inv.getArgument(0));

        Prescription saved = service.create(prescription);
        assertThat(saved.id).isNull();
        assertThat(saved.medication).isEqualTo("Ibuprofen");
        assertThat(saved.dosage).isEqualTo("200 mg");
        assertThat(saved.frequency).isEqualTo("As needed");
    }

    @Test
    void completesActivePrescription() {
        Prescription active = sample();
        active.id = 6L;
        when(repository.findById(6L)).thenReturn(Optional.of(active));
        when(repository.save(any(Prescription.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.complete(6L).status).isEqualTo(PrescriptionStatus.COMPLETED);
    }

    @Test
    void repeatingCompletionIsIdempotent() {
        Prescription completed = sample();
        completed.id = 7L;
        completed.status = PrescriptionStatus.COMPLETED;
        when(repository.findById(7L)).thenReturn(Optional.of(completed));

        assertThat(service.complete(7L).status).isEqualTo(PrescriptionStatus.COMPLETED);
    }

    @Test
    void rejectsCompletingCancelledPrescription() {
        Prescription cancelled = sample();
        cancelled.id = 8L;
        cancelled.status = PrescriptionStatus.CANCELLED;
        when(repository.findById(8L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> service.complete(8L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsCancellingCompletedPrescription() {
        Prescription completed = sample();
        completed.id = 9L;
        completed.status = PrescriptionStatus.COMPLETED;
        when(repository.findById(9L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> service.cancel(9L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void byPatientRejectsUnknownPatient() {
        when(patients.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> service.byPatient(404L, PageRequest.of(0, 10)))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void rejectsUpdatingCompletedOrCancelledPrescription() {
        Prescription completed = sample();
        completed.id = 10L;
        completed.status = PrescriptionStatus.COMPLETED;
        when(repository.findById(10L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> service.update(10L, sample()))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);

        Prescription cancelled = sample();
        cancelled.id = 11L;
        cancelled.status = PrescriptionStatus.CANCELLED;
        when(repository.findById(11L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> service.update(11L, sample()))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    private static Prescription sample() {
        Prescription prescription = new Prescription();
        prescription.patientId = 1L;
        prescription.doctorId = 2L;
        prescription.medication = "Paracetamol";
        prescription.dosage = "500 mg";
        prescription.frequency = "Twice daily";
        prescription.status = PrescriptionStatus.ACTIVE;
        return prescription;
    }
}
