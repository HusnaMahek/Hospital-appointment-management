package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record WaitlistRequest(
        @NotNull Long doctorId,
        @NotNull Long patientId,
        @NotNull LocalDate appointmentDate,
        @NotNull LocalTime preferredStartTime
) {}
