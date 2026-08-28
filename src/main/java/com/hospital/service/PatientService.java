package com.hospital.service;

import com.hospital.dto.PatientRequest;
import com.hospital.model.Patient;
import com.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient create(PatientRequest request) {
        return patientRepository.save(new Patient(
                request.name(), request.email(), request.phone(), request.dateOfBirth()));
    }

    public List<Patient> getAll() {
        return patientRepository.findAll();
    }

    public Patient get(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
    }

    public Patient update(Long id, PatientRequest request) {
        Patient patient = get(id);
        patient.setName(request.name());
        patient.setEmail(request.email());
        patient.setPhone(request.phone());
        patient.setDateOfBirth(request.dateOfBirth());
        return patientRepository.save(patient);
    }

    public void delete(Long id) {
        patientRepository.delete(get(id));
    }
}
