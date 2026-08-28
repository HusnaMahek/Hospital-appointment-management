package com.hospital.dto;

import com.hospital.model.Role;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank String password,
        Role role
) {}
