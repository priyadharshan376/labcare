package com.labcare.lims.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public class PatientDtos {
    public record PatientRequest(
            @NotBlank String fullName,
            @Email String email,
            @NotBlank String phone,
            LocalDate dateOfBirth,
            String gender,
            String address
    ) {}
}
