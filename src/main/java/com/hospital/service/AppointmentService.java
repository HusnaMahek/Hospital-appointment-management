package com.hospital.service;

import com.hospital.dto.AppointmentRequest;
import com.hospital.model.*;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DoctorScheduleRepository;
import com.hospital.repository.PatientRepository;
import  com.hospital.model.*;
import  com.hospital.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;

@Service
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final WaitlistService waitlistService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository,
                              DoctorScheduleRepository scheduleRepository,
                              WaitlistService waitlistService) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.scheduleRepository = scheduleRepository;
        this.waitlistService = waitlistService;
    }

    @Transactional
    public Appointment book(AppointmentRequest request) {
        Doctor doctor = doctorRepository.findById(request.doctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

        if (!request.startTime().isBefore(request.endTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        if (request.appointmentDate().isBefore(java.time.LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book an appointment in the past");
        }

        DayOfWeek day = request.appointmentDate().getDayOfWeek();

        DoctorSchedule schedule = scheduleRepository
                .findByDoctorIdAndDayOfWeek(doctor.getId(), day)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Doctor is not working on " + day));

        if (request.startTime().isBefore(schedule.getStartTime()) ||
                request.endTime().isAfter(schedule.getEndTime())) {
            throw new IllegalArgumentException("Appointment is outside doctor's working hours");
        }

        long minutes = java.time.Duration.between(
                request.startTime(), request.endTime()).toMinutes();

        if (minutes != schedule.getSlotMinutes()) {
            throw new IllegalArgumentException(
                    "Appointment duration must be exactly " + schedule.getSlotMinutes() + " minutes");
        }

        boolean conflict = appointmentRepository
                .existsByDoctorIdAndAppointmentDateAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        doctor.getId(),
                        request.appointmentDate(),
                        AppointmentStatus.BOOKED,
                        request.endTime(),
                        request.startTime()
                );

        if (conflict) {
            throw new IllegalArgumentException("Doctor already has an overlapping appointment");
        }

        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setStartTime(request.startTime());
        appointment.setEndTime(request.endTime());
        appointment.setStatus(AppointmentStatus.BOOKED);

        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getDoctorAppointments(Long doctorId,
                                                    java.time.LocalDate date) {
        return appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, date);
    }

    public List<Appointment> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentDateDescStartTimeDesc(patientId);
    }

    @Transactional
    public Appointment cancel(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException("Only booked appointments can be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment saved = appointmentRepository.save(appointment);

        waitlistService.notifyNextPatient(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                appointment.getStartTime()
        );

        return saved;
    }

    public Appointment complete(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        appointment.setStatus(AppointmentStatus.COMPLETED);
        return appointmentRepository.save(appointment);
    }
}
