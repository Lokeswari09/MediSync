package com.medisync;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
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
class DoctorServiceTest {

    @Mock
    private DoctorRepository repository;
    @Mock
    private AppointmentRepository appointments;
    @Mock
    private PrescriptionRepository prescriptions;

    @InjectMocks
    private DoctorService service;

    @Test
    void deleteRejectsDoctorWithLinkedAppointments() {
        Doctor existing = new Doctor();
        existing.id = 3L;
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        when(appointments.existsByDoctorId(3L)).thenReturn(true);

        assertThatThrownBy(() -> service.delete(3L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deleteRemovesUnreferencedDoctor() {
        Doctor existing = new Doctor();
        existing.id = 4L;
        when(repository.findById(4L)).thenReturn(Optional.of(existing));

        service.delete(4L);
        verify(repository).delete(existing);
    }
}
