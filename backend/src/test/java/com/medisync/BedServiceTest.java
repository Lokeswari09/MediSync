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
class BedServiceTest {

    @Mock
    private BedRepository repository;

    @InjectMocks
    private BedService service;

    @Test
    void createClearsClientSuppliedId() {
        Bed bed = sample();
        bed.id = 42L;
        when(repository.save(any(Bed.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.create(bed).id).isNull();
    }

    @Test
    void updateCopiesEditableFieldsOntoExistingBed() {
        Bed existing = sample();
        existing.id = 7L;
        Bed input = sample();
        input.ward = "  ICU  ";
        input.bedNumber = " B-2 ";
        input.status = BedStatus.MAINTENANCE;
        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Bed.class))).thenAnswer(inv -> inv.getArgument(0));

        Bed saved = service.update(7L, input);
        assertThat(saved.id).isEqualTo(7L);
        assertThat(saved.ward).isEqualTo("ICU");
        assertThat(saved.bedNumber).isEqualTo("B-2");
        assertThat(saved.status).isEqualTo(BedStatus.MAINTENANCE);
    }

    @Test
    void createRejectsDuplicateWardAndBedNumber() {
        Bed bed = sample();
        when(repository.existsByWardIgnoreCaseAndBedNumberIgnoreCase("General", "A-1"))
            .thenReturn(true);

        assertThatThrownBy(() -> service.create(bed))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void updateRejectsBedTakenByAnotherRecord() {
        Bed existing = sample();
        existing.id = 7L;
        Bed input = sample();
        input.bedNumber = "A-2";
        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.existsByWardIgnoreCaseAndBedNumberIgnoreCaseAndIdNot(
            "General", "A-2", 7L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(7L, input))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void getRejectsUnknownBed() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }

    private static Bed sample() {
        Bed bed = new Bed();
        bed.ward = "General";
        bed.bedNumber = "A-1";
        bed.status = BedStatus.AVAILABLE;
        return bed;
    }
}
