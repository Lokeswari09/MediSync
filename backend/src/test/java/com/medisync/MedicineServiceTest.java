package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MedicineServiceTest {

    @Mock
    private MedicineRepository repository;

    @InjectMocks
    private MedicineService service;

    @Test
    void createTrimsTextFieldsAndClearsId() {
        Medicine medicine = sample();
        medicine.id = 12L;
        medicine.name = "  Amoxicillin  ";
        medicine.batch = " B-77 ";
        when(repository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        Medicine saved = service.create(medicine);
        assertThat(saved.id).isNull();
        assertThat(saved.name).isEqualTo("Amoxicillin");
        assertThat(saved.batch).isEqualTo("B-77");
    }

    @Test
    void updateCopiesEditableFieldsOntoExistingMedicine() {
        Medicine existing = sample();
        existing.id = 3L;
        Medicine input = sample();
        input.quantity = 5;
        input.unitPrice = new BigDecimal("2.50");
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        Medicine saved = service.update(3L, input);
        assertThat(saved.id).isEqualTo(3L);
        assertThat(saved.quantity).isEqualTo(5);
        assertThat(saved.unitPrice).isEqualByComparingTo("2.50");
    }

    @Test
    void getRejectsUnknownMedicine() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(404L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void adjustsStockUpAndDown() {
        Medicine medicine = sample();
        medicine.id = 9L;
        medicine.quantity = 10;
        when(repository.findById(9L)).thenReturn(Optional.of(medicine));
        when(repository.save(any(Medicine.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.adjustStock(9L, 5).quantity).isEqualTo(15);

        medicine.quantity = 10;
        assertThat(service.adjustStock(9L, -4).quantity).isEqualTo(6);
    }

    @Test
    void rejectsStockAdjustmentBelowZero() {
        Medicine medicine = sample();
        medicine.id = 9L;
        medicine.quantity = 3;
        when(repository.findById(9L)).thenReturn(Optional.of(medicine));

        assertThatThrownBy(() -> service.adjustStock(9L, -4))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsZeroStockAdjustment() {
        assertThatThrownBy(() -> service.adjustStock(9L, 0))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsDispensingFromExpiredBatch() {
        Medicine expired = sample();
        expired.id = 10L;
        expired.quantity = 20;
        expired.expiryDate = LocalDate.now().minusDays(1);
        when(repository.findById(10L)).thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> service.adjustStock(10L, -2))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deleteRejectsMedicineWithStockAndAllowsEmptyBatch() {
        Medicine stocked = sample();
        stocked.id = 11L;
        stocked.quantity = 5;
        when(repository.findById(11L)).thenReturn(Optional.of(stocked));

        assertThatThrownBy(() -> service.delete(11L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);

        Medicine empty = sample();
        empty.id = 12L;
        empty.quantity = 0;
        when(repository.findById(12L)).thenReturn(Optional.of(empty));

        service.delete(12L);
        org.mockito.Mockito.verify(repository).delete(empty);
    }

    @Test
    void byBatchRejectsBlankInputAndTrimsQuery() {
        var pageable = org.springframework.data.domain.PageRequest.of(0, 10);
        assertThatThrownBy(() -> service.byBatch("  ", pageable))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        when(repository.findByBatchIgnoreCase("B-77", pageable))
            .thenReturn(org.springframework.data.domain.Page.empty());
        assertThat(service.byBatch(" B-77 ", pageable)).isEmpty();
    }

    private static Medicine sample() {
        Medicine medicine = new Medicine();
        medicine.name = "Paracetamol";
        medicine.batch = "B-1";
        medicine.quantity = 100;
        medicine.expiryDate = LocalDate.now().plusYears(1);
        medicine.unitPrice = new BigDecimal("1.25");
        return medicine;
    }
}
