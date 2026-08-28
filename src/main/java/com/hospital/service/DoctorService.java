package com.hospital.service;

import com.hospital.dto.DoctorRequest;
import com.hospital.dto.ScheduleRequest;
import com.hospital.model.Doctor;
import com.hospital.model.DoctorSchedule;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DoctorScheduleRepository;
import com.hospital.dto.*;
import com.hospital.model.*;
import com.hospital.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository scheduleRepository;

    public DoctorService(DoctorRepository doctorRepository,
                         DoctorScheduleRepository scheduleRepository) {
        this.doctorRepository = doctorRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public Doctor createDoctor(DoctorRequest request) {
        return doctorRepository.save(
                new Doctor(request.name(), request.specialization(), request.email()));
    }

    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctor(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));
    }

    public DoctorSchedule addOrUpdateSchedule(Long doctorId, ScheduleRequest request) {
        Doctor doctor = getDoctor(doctorId);

        DoctorSchedule schedule = scheduleRepository
                .findByDoctorIdAndDayOfWeek(doctorId, request.dayOfWeek())
                .orElseGet(DoctorSchedule::new);

        if (request.startTime().isAfter(request.endTime()) ||
                request.startTime().equals(request.endTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        schedule.setDoctor(doctor);
        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setSlotMinutes(request.slotMinutes());

        return scheduleRepository.save(schedule);
    }

    public List<DoctorSchedule> getSchedule(Long doctorId) {
        getDoctor(doctorId);
        return scheduleRepository.findByDoctorId(doctorId);
    }
}
