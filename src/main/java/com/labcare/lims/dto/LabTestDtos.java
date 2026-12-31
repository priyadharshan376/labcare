package com.labcare.lims.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class LabTestDtos {
    public record LabTestRequest(
            @NotBlank String code,
            @NotBlank String name,
            @NotBlank String category,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            String referenceRange,
            Integer turnaroundHours
    ) {}
}
