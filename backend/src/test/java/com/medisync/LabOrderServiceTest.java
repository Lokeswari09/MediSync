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
class LabOrderServiceTest {

    @Mock
    private LabOrderRepository repository;
    @Mock
    private PatientRepository patients;

    @InjectMocks
    private LabOrderService service;

    @Test
    void createRejectsUnknownPatient() {
        LabOrder order = sample();
        when(patients.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(order))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createTrimsFieldsAndClearsId() {
        LabOrder order = sample();
        order.id = 6L;
        order.testName = "  CBC  ";
        order.result = "  normal  ";
        when(patients.existsById(1L)).thenReturn(true);
        when(repository.save(any(LabOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        LabOrder saved = service.create(order);
        assertThat(saved.id).isNull();
        assertThat(saved.testName).isEqualTo("CBC");
        assertThat(saved.result).isEqualTo("normal");
    }

    @Test
    void updateCopiesStatusAndResult() {
        LabOrder existing = sample();
        existing.id = 2L;
        LabOrder input = sample();
        input.status = LabOrderStatus.COMPLETED;
        input.result = "  negative  ";
        when(repository.findById(2L)).thenReturn(Optional.of(existing));
        when(patients.existsById(1L)).thenReturn(true);
        when(repository.save(any(LabOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        LabOrder saved = service.update(2L, input);
        assertThat(saved.status).isEqualTo(LabOrderStatus.COMPLETED);
        assertThat(saved.result).isEqualTo("negative");
    }

    private static LabOrder sample() {
        LabOrder order = new LabOrder();
        order.patientId = 1L;
        order.testName = "Blood panel";
        order.status = LabOrderStatus.PENDING;
        return order;
    }
}
