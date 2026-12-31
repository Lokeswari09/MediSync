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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository repository;
    @Mock
    private AppointmentRepository appointments;
    @Mock
    private InvoiceRepository invoices;
    @Mock
    private LabOrderRepository labOrders;
    @Mock
    private PrescriptionRepository prescriptions;

    @InjectMocks
    private PatientService service;

    @Test
    void createNormalizesFieldsAndClearsId() {
        Patient input = new Patient();
        input.id = 99L;
        input.name = "  Jane Doe  ";
        input.email = "  Jane.Doe@Example.COM ";
        input.phone = " 555-0102 ";
        input.bloodGroup = " a+ ";

        when(repository.findByEmailIgnoreCase("jane.doe@example.com")).thenReturn(Optional.empty());
        when(repository.save(any(Patient.class))).thenAnswer(inv -> inv.getArgument(0));

        Patient saved = service.create(input);
        assertThat(saved.id).isNull();
        assertThat(saved.name).isEqualTo("Jane Doe");
        assertThat(saved.email).isEqualTo("jane.doe@example.com");
        assertThat(saved.phone).isEqualTo("555-0102");
        assertThat(saved.bloodGroup).isEqualTo("A+");
    }

    @Test
    void createRejectsDuplicateEmail() {
        Patient existing = new Patient();
        existing.id = 5L;
        existing.email = "dup@example.com";

        Patient input = new Patient();
        input.name = "Dup";
        input.email = "DUP@example.com";
        input.phone = "555";
        input.bloodGroup = "O+";

        when(repository.findByEmailIgnoreCase("dup@example.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.create(input))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void createRejectsInvalidBloodGroup() {
        Patient input = new Patient();
        input.name = "Invalid Blood";
        input.email = "valid@example.com";
        input.phone = "555-0103";
        input.bloodGroup = "XYZ";

        assertThatThrownBy(() -> service.create(input))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void deleteRejectsPatientWithLinkedRecords() {
        Patient existing = new Patient();
        existing.id = 4L;
        when(repository.findById(4L)).thenReturn(Optional.of(existing));
        when(appointments.existsByPatientId(4L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(4L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deleteRemovesUnreferencedPatient() {
        Patient existing = new Patient();
        existing.id = 5L;
        when(repository.findById(5L)).thenReturn(Optional.of(existing));

        service.delete(5L);
        org.mockito.Mockito.verify(repository).delete(existing);
    }
}
