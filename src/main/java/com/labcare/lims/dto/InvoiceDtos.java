package com.labcare.lims.dto;

import jakarta.validation.constraints.NotBlank;

public class InvoiceDtos {
    public record PayInvoiceRequest(
            @NotBlank String paymentMethod
    ) {}
}
