package com.medisync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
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

    @Test
    void cancelsScheduledAppointment() {
        Appointment scheduled = sample();
        scheduled.id = 5L;
        when(repository.findById(5L)).thenReturn(Optional.of(scheduled));
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.cancel(5L).status).isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void repeatedCancellationIsIdempotent() {
        Appointment cancelled = sample();
        cancelled.id = 6L;
        cancelled.status = AppointmentStatus.CANCELLED;
        when(repository.findById(6L)).thenReturn(Optional.of(cancelled));

        assertThat(service.cancel(6L).status).isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void rejectsCancellingCompletedAppointment() {
        Appointment completed = sample();
        completed.id = 7L;
        completed.status = AppointmentStatus.COMPLETED;
        when(repository.findById(7L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> service.cancel(7L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void completesScheduledAppointment() {
        Appointment scheduled = sample();
        scheduled.id = 8L;
        when(repository.findById(8L)).thenReturn(Optional.of(scheduled));
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.complete(8L).status).isEqualTo(AppointmentStatus.COMPLETED);
    }

    @Test
    void repeatedCompletionIsIdempotent() {
        Appointment completed = sample();
        completed.id = 9L;
        completed.status = AppointmentStatus.COMPLETED;
        when(repository.findById(9L)).thenReturn(Optional.of(completed));

        assertThat(service.complete(9L).status).isEqualTo(AppointmentStatus.COMPLETED);
    }

    @Test
    void rejectsCompletingCancelledAppointment() {
        Appointment cancelled = sample();
        cancelled.id = 10L;
        cancelled.status = AppointmentStatus.CANCELLED;
        when(repository.findById(10L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> service.complete(10L))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void rejectsUpdatingCompletedOrCancelledAppointment() {
        Appointment completed = sample();
        completed.id = 11L;
        completed.status = AppointmentStatus.COMPLETED;
        when(repository.findById(11L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> service.update(11L, sample()))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);

        Appointment cancelled = sample();
        cancelled.id = 12L;
        cancelled.status = AppointmentStatus.CANCELLED;
        when(repository.findById(12L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> service.update(12L, sample()))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void doctorScheduleRejectsUnknownDoctor() {
        when(doctors.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.doctorSchedule(
                99L, java.time.LocalDate.now(), org.springframework.data.domain.PageRequest.of(0, 10)))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void reschedulesActiveAppointmentToFutureSlot() {
        Appointment existing = sample();
        existing.id = 13L;
        LocalDateTime nextSlot = LocalDateTime.now().plusDays(3);
        when(repository.findById(13L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment updated = service.reschedule(13L, nextSlot);
        assertThat(updated.scheduledAt).isEqualTo(nextSlot);
    }

    @Test
    void rejectsReschedulingToPastOrTerminalAppointment() {
        Appointment existing = sample();
        existing.id = 14L;
        when(repository.findById(14L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.reschedule(14L, LocalDateTime.now().minusHours(1)))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.BAD_REQUEST);

        Appointment cancelled = sample();
        cancelled.id = 15L;
        cancelled.status = AppointmentStatus.CANCELLED;
        when(repository.findById(15L)).thenReturn(Optional.of(cancelled));

        assertThatThrownBy(() -> service.reschedule(15L, LocalDateTime.now().plusDays(1)))
            .isInstanceOf(ResponseStatusException.class)
            .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
            .isEqualTo(HttpStatus.CONFLICT);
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
