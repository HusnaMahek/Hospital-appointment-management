package com.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record DoctorRequest(
        @NotBlank String name,
        @NotBlank String specialization,
        @Email @NotBlank String email
) {}
