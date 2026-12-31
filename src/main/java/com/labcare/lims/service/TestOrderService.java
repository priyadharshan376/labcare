package com.labcare.lims.service;

import com.labcare.lims.dto.OrderDtos.CreateOrderRequest;
import com.labcare.lims.dto.OrderDtos.UpdateOrderRequest;
import com.labcare.lims.exception.BadRequestException;
import com.labcare.lims.exception.ResourceNotFoundException;
import com.labcare.lims.model.*;
import com.labcare.lims.repository.InvoiceRepository;
import com.labcare.lims.repository.TestOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TestOrderService {

    private final TestOrderRepository orderRepo;
    private final InvoiceRepository invoiceRepo;
    private final PatientService patientService;
    private final LabTestService labTestService;

    public TestOrderService(TestOrderRepository orderRepo,
                            InvoiceRepository invoiceRepo,
                            PatientService patientService,
                            LabTestService labTestService) {
        this.orderRepo = orderRepo;
        this.invoiceRepo = invoiceRepo;
        this.patientService = patientService;
        this.labTestService = labTestService;
    }

    @Transactional
    public TestOrder createOrder(CreateOrderRequest req, String actorEmail) {
        Patient patient = patientService.getById(req.patientId());
        LabTestCatalog test = labTestService.getById(req.testId());

        TestOrder order = new TestOrder();
        order.setPatient(patient);
        order.setTest(test);
        order.setStatus(OrderStatus.ORDERED);
        order.setNotes(req.notes());
        order.setOrderedByEmail(actorEmail);
        TestOrder savedOrder = orderRepo.save(order);

        Invoice invoice = new Invoice();
        invoice.setOrder(savedOrder);
        invoice.setPatient(patient);
        invoice.setAmount(test.getPrice());
        invoice.setStatus(InvoiceStatus.PENDING);
        invoiceRepo.save(invoice);

        return savedOrder;
    }

    public List<TestOrder> listAll(Long patientId) {
        if (patientId != null) {
            return orderRepo.findByPatientId(patientId);
        }
        return orderRepo.findAll();
    }

    public TestOrder getById(Long id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Test order not found: " + id));
    }

    @Transactional
    public TestOrder updateOrder(Long id, UpdateOrderRequest req, String actorEmail, boolean isDoctorOrAdmin) {
        TestOrder order = getById(id);

        if (req.resultValue() != null) {
            order.setResultValue(req.resultValue());
            order.setTechnicianEmail(actorEmail);
            if (order.getStatus() == OrderStatus.ORDERED || order.getStatus() == OrderStatus.SAMPLE_COLLECTED
                    || order.getStatus() == OrderStatus.IN_PROGRESS) {
                order.setStatus(OrderStatus.COMPLETED);
            }
        }

        if (req.notes() != null) {
            order.setNotes(req.notes());
        }

        if (req.status() != null) {
            if (req.status() == OrderStatus.VERIFIED) {
                if (!isDoctorOrAdmin) {
                    throw new BadRequestException("Only a Doctor or Admin can verify test results");
                }
                if (order.getResultValue() == null || order.getResultValue().isBlank()) {
                    throw new BadRequestException("Cannot verify an order without test results");
                }
                order.setVerifiedByEmail(actorEmail);
            }
            order.setStatus(req.status());
        }

        return orderRepo.save(order);
    }
}
