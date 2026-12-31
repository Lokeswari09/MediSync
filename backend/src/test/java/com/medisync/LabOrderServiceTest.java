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

    @Test
    void completesPendingOrderWithResult() {
        LabOrder pending = sample();
        pending.id = 5L;
        when(repository.findById(5L)).thenReturn(Optional.of(pending));
        when(repository.save(any(LabOrder.class))).thenAnswer(inv -> inv.getArgument(0));

        LabOrder completed = service.complete(5L, "  negative  ");
        assertThat(completed.status).isEqualTo(LabOrderStatus.COMPLETED);
        assertThat(completed.result).isEqualTo("negative");
    }

    @Test
    void rejectsCompletingOrderTwice() {
        LabOrder done = sample();
        done.id = 6L;
        done.status = LabOrderStatus.COMPLETED;
        when(repository.findById(6L)).thenReturn(Optional.of(done));

        assertThatThrownBy(() -> service.complete(6L, "again"))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsBlankResult() {
        LabOrder pending = sample();
        pending.id = 7L;
        when(repository.findById(7L)).thenReturn(Optional.of(pending));

        assertThatThrownBy(() -> service.complete(7L, "  "))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsCreatingCompletedOrderWithoutResult() {
        LabOrder order = sample();
        order.status = LabOrderStatus.COMPLETED;
        order.result = "  ";
        when(patients.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(order))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsUpdatingToCompletedWithoutResult() {
        LabOrder existing = sample();
        existing.id = 3L;
        LabOrder input = sample();
        input.status = LabOrderStatus.COMPLETED;
        input.result = null;
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        when(patients.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(3L, input))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsUpdatingCompletedOrder() {
        LabOrder completed = sample();
        completed.id = 8L;
        completed.status = LabOrderStatus.COMPLETED;
        completed.result = "Normal";
        when(repository.findById(8L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> service.update(8L, sample()))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void searchTrimsQueryAndDelegatesToRepository() {
        var pageable = org.springframework.data.domain.PageRequest.of(0, 10);
        when(repository.findByTestNameContainingIgnoreCaseOrResultContainingIgnoreCase(
                "CBC", "CBC", pageable))
            .thenReturn(org.springframework.data.domain.Page.empty());

        assertThat(service.search(" CBC ", pageable)).isEmpty();
    }

    private static LabOrder sample() {
        LabOrder order = new LabOrder();
        order.patientId = 1L;
        order.testName = "Blood panel";
        order.status = LabOrderStatus.PENDING;
        return order;
    }
}
