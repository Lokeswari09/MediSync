package com.medisync;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for appointment scheduling and updates.
 */
@Service
public class AppointmentService {

    private final AppointmentRepository repository;
    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public AppointmentService(
            AppointmentRepository repository,
            PatientRepository patients,
            DoctorRepository doctors) {
        this.repository = repository;
        this.patients = patients;
        this.doctors = doctors;
    }

    public List<Appointment> listAll() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Page<Appointment> page(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Appointment> onDate(LocalDate date, Pageable pageable) {
        return repository.findByScheduledAtBetween(
            date.atStartOfDay(), date.atTime(LocalTime.MAX), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Appointment> byStatus(AppointmentStatus status, Pageable pageable) {
        return repository.findByStatus(status, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Appointment> byDoctor(Long doctorId, Pageable pageable) {
        if (!doctors.existsById(doctorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        return repository.findByDoctorId(doctorId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Appointment> doctorSchedule(Long doctorId, LocalDate date, Pageable pageable) {
        if (!doctors.existsById(doctorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }
        return repository.findByDoctorIdAndScheduledAtBetween(
            doctorId, date.atStartOfDay(), date.atTime(LocalTime.MAX), pageable);
    }

    @Transactional(readOnly = true)
    public Page<Appointment> byPatient(Long patientId, Pageable pageable) {
        if (!patients.existsById(patientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }
        return repository.findByPatientId(patientId, pageable);
    }

    @Transactional(readOnly = true)
    public AppointmentSummary summary() {
        return new AppointmentSummary(
            repository.count(),
            repository.countByStatus(AppointmentStatus.SCHEDULED),
            repository.countByStatus(AppointmentStatus.COMPLETED),
            repository.countByStatus(AppointmentStatus.CANCELLED)
        );
    }

    @Transactional(readOnly = true)
    public Page<Appointment> upcoming(int days, Pageable pageable) {
        if (days < 1 || days > 90) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Days must be between 1 and 90");
        }
        LocalDateTime now = LocalDateTime.now();
        return repository.findByScheduledAtBetweenAndStatus(
            now, now.plusDays(days), AppointmentStatus.SCHEDULED, pageable);
    }

    public Appointment getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
    }

    @Transactional
    public Appointment create(Appointment input) {
        validateReferencesAndStatus(input);
        ensureNoSchedulingConflict(input, null);
        input.id = null;
        input.reason = input.reason.trim();
        return repository.save(input);
    }

    @Transactional
    public Appointment update(Long id, Appointment input) {
        Appointment existing = getById(id);
        if (existing.status == AppointmentStatus.COMPLETED
                || existing.status == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Completed or cancelled appointments cannot be modified");
        }
        validateReferencesAndStatus(input);
        ensureNoSchedulingConflict(input, id);
        existing.patientId = input.patientId;
        existing.doctorId = input.doctorId;
        existing.scheduledAt = input.scheduledAt;
        existing.status = input.status;
        existing.reason = input.reason.trim();
        return repository.save(existing);
    }

    /**
     * Cancels an active appointment. Completed appointments are historical and
     * cannot be cancelled; repeated cancellation is idempotent.
     */
    @Transactional
    public Appointment cancel(Long id) {
        Appointment appointment = getById(id);
        if (appointment.status == AppointmentStatus.COMPLETED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Completed appointments cannot be cancelled");
        }
        if (appointment.status == AppointmentStatus.CANCELLED) {
            return appointment;
        }
        appointment.status = AppointmentStatus.CANCELLED;
        return repository.save(appointment);
    }

    /**
     * Marks an active appointment as completed. Cancelled appointments cannot be
     * completed; repeated completion is idempotent.
     */
    @Transactional
    public Appointment complete(Long id) {
        Appointment appointment = getById(id);
        if (appointment.status == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Cancelled appointments cannot be completed");
        }
        if (appointment.status == AppointmentStatus.COMPLETED) {
            return appointment;
        }
        appointment.status = AppointmentStatus.COMPLETED;
        return repository.save(appointment);
    }

    /**
     * Reschedules an active appointment to a new future slot, preserving conflict checks.
     */
    @Transactional
    public Appointment reschedule(Long id, LocalDateTime scheduledAt) {
        Appointment existing = getById(id);
        if (existing.status == AppointmentStatus.COMPLETED
                || existing.status == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Completed or cancelled appointments cannot be rescheduled");
        }
        if (scheduledAt == null || scheduledAt.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Scheduled time must be in the future");
        }
        existing.scheduledAt = scheduledAt;
        ensureNoSchedulingConflict(existing, id);
        return repository.save(existing);
    }

    private void validateReferencesAndStatus(Appointment value) {
        if (value.scheduledAt == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Scheduled time is required");
        }
        if (value.status == AppointmentStatus.SCHEDULED
                && value.scheduledAt.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Scheduled time cannot be in the past");
        }
        if (!patients.existsById(value.patientId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown patient");
        }
        if (!doctors.existsById(value.doctorId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown doctor");
        }
    }

    /**
     * A clinician cannot hold two active appointments at the same instant, and a
     * patient cannot be booked into two places at once.
     */
    private void ensureNoSchedulingConflict(Appointment value, Long excludeId) {
        if (value.status != AppointmentStatus.SCHEDULED) {
            return;
        }
        boolean doctorBusy = excludeId == null
            ? repository.existsByDoctorIdAndScheduledAtAndStatus(
                value.doctorId, value.scheduledAt, AppointmentStatus.SCHEDULED)
            : repository.existsByDoctorIdAndScheduledAtAndStatusAndIdNot(
                value.doctorId, value.scheduledAt, AppointmentStatus.SCHEDULED, excludeId);
        if (doctorBusy) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Doctor already has an appointment at this time");
        }
        boolean patientBusy = excludeId == null
            ? repository.existsByPatientIdAndScheduledAtAndStatus(
                value.patientId, value.scheduledAt, AppointmentStatus.SCHEDULED)
            : repository.existsByPatientIdAndScheduledAtAndStatusAndIdNot(
                value.patientId, value.scheduledAt, AppointmentStatus.SCHEDULED, excludeId);
        if (patientBusy) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Patient already has an appointment at this time");
        }
    }
}
