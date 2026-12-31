package com.medisync;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentRepository extends JpaRepository<Appointment,Long> {

    Page<Appointment> findByScheduledAtBetween(
        LocalDateTime from, LocalDateTime to, Pageable pageable);

    Page<Appointment> findByStatus(AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByPatientId(Long patientId, Pageable pageable);

    Page<Appointment> findByDoctorId(Long doctorId, Pageable pageable);

    Page<Appointment> findByDoctorIdAndScheduledAtBetween(
        Long doctorId, LocalDateTime from, LocalDateTime to, Pageable pageable);

    long countByStatus(AppointmentStatus status);

    Page<Appointment> findByScheduledAtBetweenAndStatus(
        LocalDateTime from, LocalDateTime to, AppointmentStatus status, Pageable pageable);

    boolean existsByDoctorIdAndScheduledAtAndStatus(
        Long doctorId, LocalDateTime scheduledAt, AppointmentStatus status);

    boolean existsByDoctorIdAndScheduledAtAndStatusAndIdNot(
        Long doctorId, LocalDateTime scheduledAt, AppointmentStatus status, Long id);

    boolean existsByPatientIdAndScheduledAtAndStatus(
        Long patientId, LocalDateTime scheduledAt, AppointmentStatus status);

    boolean existsByPatientIdAndScheduledAtAndStatusAndIdNot(
        Long patientId, LocalDateTime scheduledAt, AppointmentStatus status, Long id);

    boolean existsByPatientId(Long patientId);

    boolean existsByDoctorId(Long doctorId);
}
