package com.hospital.repository;

import com.hospital.model.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, Long> {
    List<WaitlistEntry> findByDoctorIdAndAppointmentDateAndNotifiedFalseOrderByCreatedAtAsc(
            Long doctorId, LocalDate appointmentDate);
}
