package com.labcare.lims.controller;

import com.labcare.lims.dto.InvoiceDtos.PayInvoiceRequest;
import com.labcare.lims.model.Invoice;
import com.labcare.lims.service.BillingService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/invoices")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public List<Invoice> list(@RequestParam(required = false) Long patientId) {
        return billingService.list(patientId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public Invoice getById(@PathVariable Long id) {
        return billingService.getById(id);
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public Invoice pay(@PathVariable Long id, @Valid @RequestBody PayInvoiceRequest request) {
        return billingService.markPaid(id, request.paymentMethod());
    }
}
