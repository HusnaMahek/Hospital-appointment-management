package com.hospital.controller;

import com.hospital.dto.DoctorRequest;
import com.hospital.dto.ScheduleRequest;
import com.hospital.model.Doctor;
import com.hospital.model.DoctorSchedule;
import com.hospital.dto.*;
import com.hospital.model.*;
import com.hospital.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping
    public List<Doctor> getDoctors() {
        return doctorService.getDoctors();
    }

    @GetMapping("/{id}")
    public Doctor getDoctor(@PathVariable Long id) {
        return doctorService.getDoctor(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public ResponseEntity<Doctor> createDoctor(@Valid @RequestBody DoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.createDoctor(request));
    }

    @PutMapping("/{doctorId}/schedule")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','STAFF')")
    public DoctorSchedule updateSchedule(@PathVariable Long doctorId,
                                         @Valid @RequestBody ScheduleRequest request) {
        return doctorService.addOrUpdateSchedule(doctorId, request);
    }

    @GetMapping("/{doctorId}/schedule")
    public List<DoctorSchedule> getSchedule(@PathVariable Long doctorId) {
        return doctorService.getSchedule(doctorId);
    }
}
