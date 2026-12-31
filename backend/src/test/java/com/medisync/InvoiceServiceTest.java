package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    @Mock
    private InvoiceRepository repository;
    @Mock
    private PatientRepository patients;

    @InjectMocks
    private InvoiceService service;

    @Test
    void createRejectsUnknownPatient() {
        Invoice invoice = sample();
        when(patients.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(invoice))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createTrimsDescriptionAndClearsId() {
        Invoice invoice = sample();
        invoice.id = 8L;
        invoice.description = "  Consultation  ";
        when(patients.existsById(1L)).thenReturn(true);
        when(repository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice saved = service.create(invoice);
        assertThat(saved.id).isNull();
        assertThat(saved.description).isEqualTo("Consultation");
    }

    @Test
    void updateCopiesFieldsOntoExistingInvoice() {
        Invoice existing = sample();
        existing.id = 4L;
        Invoice input = sample();
        input.amount = new BigDecimal("99.00");
        input.status = InvoiceStatus.PAID;
        when(repository.findById(4L)).thenReturn(Optional.of(existing));
        when(patients.existsById(1L)).thenReturn(true);
        when(repository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        Invoice saved = service.update(4L, input);
        assertThat(saved.id).isEqualTo(4L);
        assertThat(saved.amount).isEqualByComparingTo("99.00");
        assertThat(saved.status).isEqualTo(InvoiceStatus.PAID);
    }

    private static Invoice sample() {
        Invoice invoice = new Invoice();
        invoice.patientId = 1L;
        invoice.description = "Consultation";
        invoice.amount = new BigDecimal("50.00");
        invoice.status = InvoiceStatus.UNPAID;
        return invoice;
    }

    @Test
    void paysUnpaidInvoice() {
        Invoice unpaid = sample();
        unpaid.id = 5L;
        when(repository.findById(5L)).thenReturn(Optional.of(unpaid));
        when(repository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.pay(5L).status).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void payingPaidInvoiceIsIdempotent() {
        Invoice paid = sample();
        paid.id = 6L;
        paid.status = InvoiceStatus.PAID;
        when(repository.findById(6L)).thenReturn(Optional.of(paid));

        assertThat(service.pay(6L).status).isEqualTo(InvoiceStatus.PAID);
    }

    @Test
    void rejectsPayingVoidInvoice() {
        Invoice voided = sample();
        voided.id = 7L;
        voided.status = InvoiceStatus.VOID;
        when(repository.findById(7L)).thenReturn(Optional.of(voided));

        assertThatThrownBy(() -> service.pay(7L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void voidsUnpaidInvoice() {
        Invoice unpaid = sample();
        unpaid.id = 8L;
        when(repository.findById(8L)).thenReturn(Optional.of(unpaid));
        when(repository.save(any(Invoice.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.voidInvoice(8L).status).isEqualTo(InvoiceStatus.VOID);
    }

    @Test
    void voidingVoidInvoiceIsIdempotent() {
        Invoice voided = sample();
        voided.id = 9L;
        voided.status = InvoiceStatus.VOID;
        when(repository.findById(9L)).thenReturn(Optional.of(voided));

        assertThat(service.voidInvoice(9L).status).isEqualTo(InvoiceStatus.VOID);
    }

    @Test
    void rejectsVoidingPaidInvoice() {
        Invoice paid = sample();
        paid.id = 10L;
        paid.status = InvoiceStatus.PAID;
        when(repository.findById(10L)).thenReturn(Optional.of(paid));

        assertThatThrownBy(() -> service.voidInvoice(10L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsUpdatingPaidOrVoidInvoice() {
        Invoice paid = sample();
        paid.id = 11L;
        paid.status = InvoiceStatus.PAID;
        when(repository.findById(11L)).thenReturn(Optional.of(paid));

        assertThatThrownBy(() -> service.update(11L, sample()))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);

        Invoice voided = sample();
        voided.id = 12L;
        voided.status = InvoiceStatus.VOID;
        when(repository.findById(12L)).thenReturn(Optional.of(voided));

        assertThatThrownBy(() -> service.update(12L, sample()))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void patientSummaryRejectsUnknownPatient() {
        when(patients.existsById(404L)).thenReturn(false);

        assertThatThrownBy(() -> service.patientSummary(404L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void patientSummaryDefaultsNullTotalsToZero() {
        when(patients.existsById(1L)).thenReturn(true);
        when(repository.sumAmountByPatientIdAndStatus(1L, InvoiceStatus.UNPAID)).thenReturn(null);
        when(repository.sumAmountByPatientIdAndStatus(1L, InvoiceStatus.PAID)).thenReturn(new BigDecimal("120.00"));
        when(repository.countByPatientIdAndStatus(1L, InvoiceStatus.UNPAID)).thenReturn(0L);
        when(repository.countByPatientIdAndStatus(1L, InvoiceStatus.PAID)).thenReturn(2L);
        when(repository.countByPatientIdAndStatus(1L, InvoiceStatus.VOID)).thenReturn(1L);

        InvoiceSummary summary = service.patientSummary(1L);
        assertThat(summary.unpaidTotal()).isEqualByComparingTo("0");
        assertThat(summary.paidTotal()).isEqualByComparingTo("120.00");
        assertThat(summary.paidCount()).isEqualTo(2L);
        assertThat(summary.voidCount()).isEqualTo(1L);
    }

    @Test
    void searchTrimsQueryAndDelegatesToRepository() {
        var pageable = org.springframework.data.domain.PageRequest.of(0, 10);
        when(repository.findByDescriptionContainingIgnoreCase("MRI", pageable))
            .thenReturn(org.springframework.data.domain.Page.empty());

        assertThat(service.search(" MRI ", pageable)).isEmpty();
    }
}
