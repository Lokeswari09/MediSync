package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository repository;
    @Mock
    private PatientRepository patients;
    @Mock
    private DoctorRepository doctors;

    @InjectMocks
    private AppointmentService service;

    @Test
    void createRejectsUnknownPatient() {
        Appointment appt = sample();
        when(patients.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(appt))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createTrimsReasonAndSavesValidAppointment() {
        Appointment appt = sample();
        appt.reason = "  Routine checkup  ";
        when(patients.existsById(1L)).thenReturn(true);
        when(doctors.existsById(2L)).thenReturn(true);
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment saved = service.create(appt);
        assertThat(saved.reason).isEqualTo("Routine checkup");
        assertThat(saved.id).isNull();
    }

    @Test
    void createRejectsDoctorDoubleBooking() {
        Appointment appt = sample();
        when(patients.existsById(1L)).thenReturn(true);
        when(doctors.existsById(2L)).thenReturn(true);
        when(repository.existsByDoctorIdAndScheduledAtAndStatus(
            2L, appt.scheduledAt, AppointmentStatus.SCHEDULED)).thenReturn(true);

        assertThatThrownBy(() -> service.create(appt))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void createRejectsPatientDoubleBooking() {
        Appointment appt = sample();
        when(patients.existsById(1L)).thenReturn(true);
        when(doctors.existsById(2L)).thenReturn(true);
        when(repository.existsByDoctorIdAndScheduledAtAndStatus(
            2L, appt.scheduledAt, AppointmentStatus.SCHEDULED)).thenReturn(false);
        when(repository.existsByPatientIdAndScheduledAtAndStatus(
            1L, appt.scheduledAt, AppointmentStatus.SCHEDULED)).thenReturn(true);

        assertThatThrownBy(() -> service.create(appt))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void createRejectsAppointmentScheduledInThePast() {
        Appointment appt = sample();
        appt.scheduledAt = LocalDateTime.now().minusDays(1);

        assertThatThrownBy(() -> service.create(appt))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void createAllowsCompletedAppointmentWithHistoricalTimestamp() {
        Appointment appt = sample();
        appt.status = AppointmentStatus.COMPLETED;
        appt.scheduledAt = LocalDateTime.now().minusDays(1);
        when(patients.existsById(1L)).thenReturn(true);
        when(doctors.existsById(2L)).thenReturn(true);
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.create(appt).status).isEqualTo(AppointmentStatus.COMPLETED);
    }

    private Appointment sample() {
        Appointment appt = new Appointment();
        appt.patientId = 1L;
        appt.doctorId = 2L;
        appt.scheduledAt = LocalDateTime.now().plusDays(1);
        appt.status = AppointmentStatus.SCHEDULED;
        appt.reason = "Consultation";
        return appt;
    }
}
