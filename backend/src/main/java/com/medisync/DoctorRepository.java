package com.medisync;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByEmailIgnoreCase(String email);

    Page<Doctor> findByNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCaseOrEmailContainingIgnoreCase(
        String name, String specialty, String email, Pageable pageable);

    Page<Doctor> findBySpecialtyIgnoreCase(String specialty, Pageable pageable);

    @Query("select d.specialty, count(d) from Doctor d group by d.specialty order by d.specialty")
    List<Object[]> countBySpecialty();
}
