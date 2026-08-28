package com.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record PatientRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        String phone,
        LocalDate dateOfBirth
) {}
