package com.medisync;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentRepository extends JpaRepository<Appointment,Long> {

    boolean existsByDoctorIdAndScheduledAtAndStatus(
        Long doctorId, LocalDateTime scheduledAt, AppointmentStatus status);

    boolean existsByDoctorIdAndScheduledAtAndStatusAndIdNot(
        Long doctorId, LocalDateTime scheduledAt, AppointmentStatus status, Long id);

    boolean existsByPatientIdAndScheduledAtAndStatus(
        Long patientId, LocalDateTime scheduledAt, AppointmentStatus status);

    boolean existsByPatientIdAndScheduledAtAndStatusAndIdNot(
        Long patientId, LocalDateTime scheduledAt, AppointmentStatus status, Long id);
}
