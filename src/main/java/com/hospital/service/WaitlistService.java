package com.hospital.service;

import com.hospital.dto.WaitlistRequest;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.model.WaitlistEntry;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.WaitlistRepository;
import com.hospital.model.*;
import com.hospital.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class WaitlistService {
    private final WaitlistRepository waitlistRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final EmailSimulationService emailService;

    public WaitlistService(WaitlistRepository waitlistRepository,
                           DoctorRepository doctorRepository,
                           PatientRepository patientRepository,
                           EmailSimulationService emailService) {
        this.waitlistRepository = waitlistRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.emailService = emailService;
    }

    public WaitlistEntry add(WaitlistRequest request) {
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

        WaitlistEntry entry = new WaitlistEntry();
        entry.setDoctor(doctor);
        entry.setPatient(patient);
        entry.setAppointmentDate(request.appointmentDate());
        entry.setPreferredStartTime(request.preferredStartTime());

        return waitlistRepository.save(entry);
    }

    public List<WaitlistEntry> getWaitlist(Long doctorId, LocalDate date) {
        return waitlistRepository
                .findByDoctorIdAndAppointmentDateAndNotifiedFalseOrderByCreatedAtAsc(
                        doctorId, date);
    }

    public void notifyNextPatient(Long doctorId, LocalDate date, LocalTime slot) {
        List<WaitlistEntry> entries = getWaitlist(doctorId, date);

        for (WaitlistEntry entry : entries) {
            if (!entry.getPreferredStartTime().isAfter(slot)) {
                emailService.sendWaitlistNotification(
                        entry.getPatient(),
                        "A cancelled hospital appointment slot is available on "
                                + date + " at " + slot + ". Please contact the hospital to confirm."
                );
                entry.setNotified(true);
                waitlistRepository.save(entry);
                return;
            }
        }
    }
}
