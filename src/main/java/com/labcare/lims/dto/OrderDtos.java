package com.labcare.lims.dto;

import com.labcare.lims.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public class OrderDtos {
    public record CreateOrderRequest(
            @NotNull Long patientId,
            @NotNull Long testId,
            String notes
    ) {}

    public record UpdateOrderRequest(
            OrderStatus status,
            String resultValue,
            String notes
    ) {}
}
