package com.labcare.lims.service;

import com.labcare.lims.exception.BadRequestException;
import com.labcare.lims.exception.ResourceNotFoundException;
import com.labcare.lims.model.Invoice;
import com.labcare.lims.model.InvoiceStatus;
import com.labcare.lims.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class BillingService {

    private final InvoiceRepository invoiceRepo;

    public BillingService(InvoiceRepository invoiceRepo) {
        this.invoiceRepo = invoiceRepo;
    }

    public List<Invoice> list(Long patientId) {
        if (patientId != null) {
            return invoiceRepo.findByPatientId(patientId);
        }
        return invoiceRepo.findAll();
    }

    public Invoice getById(Long id) {
        return invoiceRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found: " + id));
    }

    @Transactional
    public Invoice markPaid(Long id, String paymentMethod) {
        Invoice invoice = getById(id);
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BadRequestException("Invoice is already paid");
        }
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new BadRequestException("Cannot pay a cancelled invoice");
        }
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setPaymentMethod(paymentMethod);
        invoice.setPaidAt(Instant.now());
        return invoiceRepo.save(invoice);
    }
}
