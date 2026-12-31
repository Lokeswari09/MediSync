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

    @Test
    void occupyAndReleaseTransitionAvailableBed() {
        Bed bed = sample();
        bed.id = 10L;
        when(repository.findById(10L)).thenReturn(Optional.of(bed));
        when(repository.save(any(Bed.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.occupy(10L).status).isEqualTo(BedStatus.OCCUPIED);
        assertThat(service.release(10L).status).isEqualTo(BedStatus.AVAILABLE);
    }

    @Test
    void rejectsOccupyingMaintenanceBed() {
        Bed bed = sample();
        bed.id = 11L;
        bed.status = BedStatus.MAINTENANCE;
        when(repository.findById(11L)).thenReturn(Optional.of(bed));

        assertThatThrownBy(() -> service.occupy(11L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsMaintenanceOnOccupiedBed() {
        Bed bed = sample();
        bed.id = 12L;
        bed.status = BedStatus.OCCUPIED;
        when(repository.findById(12L)).thenReturn(Optional.of(bed));

        assertThatThrownBy(() -> service.startMaintenance(12L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deleteRejectsOccupiedBedAndAllowsAvailableBed() {
        Bed occupied = sample();
        occupied.id = 13L;
        occupied.status = BedStatus.OCCUPIED;
        when(repository.findById(13L)).thenReturn(Optional.of(occupied));

        assertThatThrownBy(() -> service.delete(13L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);

        Bed available = sample();
        available.id = 14L;
        when(repository.findById(14L)).thenReturn(Optional.of(available));

        service.delete(14L);
        org.mockito.Mockito.verify(repository).delete(available);
    }

    @Test
    void aggregatesWardBedSummaries() {
        when(repository.countByWardAndStatus()).thenReturn(java.util.List.of(
            new Object[] {"ICU", BedStatus.OCCUPIED, 3L},
            new Object[] {"ICU", BedStatus.AVAILABLE, 1L},
            new Object[] {"General", BedStatus.MAINTENANCE, 2L}
        ));

        var wards = service.wardSummaries();
        assertThat(wards).hasSize(2);
        assertThat(wards.get(0)).isEqualTo(new WardBedSummary("ICU", 4, 1, 3, 0));
        assertThat(wards.get(1)).isEqualTo(new WardBedSummary("General", 2, 0, 0, 2));
    }

    private static Bed sample() {
        Bed bed = new Bed();
        bed.ward = "General";
        bed.bedNumber = "A-1";
        bed.status = BedStatus.AVAILABLE;
        return bed;
    }
}
