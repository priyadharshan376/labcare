package com.labcare.lims;

import com.labcare.lims.dto.AuthDtos.*;
import com.labcare.lims.dto.InvoiceDtos.PayInvoiceRequest;
import com.labcare.lims.dto.LabTestDtos.LabTestRequest;
import com.labcare.lims.dto.OrderDtos.CreateOrderRequest;
import com.labcare.lims.dto.OrderDtos.UpdateOrderRequest;
import com.labcare.lims.dto.PatientDtos.PatientRequest;
import com.labcare.lims.model.*;
import com.labcare.lims.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class LabcareIntegrationTest {

    @Autowired private AuthService authService;
    @Autowired private PatientService patientService;
    @Autowired private LabTestService labTestService;
    @Autowired private TestOrderService orderService;
    @Autowired private BillingService billingService;

    @Test
    void fullWorkflowOrderBillingAndVerification() {
        AuthResponse admin = authService.register(
                new RegisterRequest("Admin User", "admin@test.com", "Secret@123", Role.ADMIN));
        assertNotNull(admin.token());

        AuthResponse login = authService.login(new LoginRequest("admin@test.com", "Secret@123"));
        assertEquals(Role.ADMIN, login.role());

        Patient patient = patientService.create(
                new PatientRequest("Arun Kumar", "arun@example.com", "9876543210",
                        LocalDate.of(1998, 5, 14), "Male", "Chennai"));
        assertNotNull(patient.getId());

        LabTestCatalog test = labTestService.create(
                new LabTestRequest("CBC01", "Complete Blood Count", "Hematology",
                        new BigDecimal("450.00"), "4.5 - 11.0", 6));

        TestOrder order = orderService.createOrder(
                new CreateOrderRequest(patient.getId(), test.getId(), "Fasting sample"),
                "reception@test.com");
        assertEquals(OrderStatus.ORDERED, order.getStatus());

        List<Invoice> invoices = billingService.list(patient.getId());
        assertEquals(1, invoices.size());
        assertEquals(InvoiceStatus.PENDING, invoices.get(0).getStatus());
        assertEquals(new BigDecimal("450.00"), invoices.get(0).getAmount());

        TestOrder completed = orderService.updateOrder(
                order.getId(),
                new UpdateOrderRequest(null, "WBC: 7.2 x10^9/L", "Normal"),
                "tech@test.com",
                false);
        assertEquals(OrderStatus.COMPLETED, completed.getStatus());

        TestOrder verified = orderService.updateOrder(
                order.getId(),
                new UpdateOrderRequest(OrderStatus.VERIFIED, null, null),
                "doctor@test.com",
                true);
        assertEquals(OrderStatus.VERIFIED, verified.getStatus());

        Invoice paid = billingService.markPaid(invoices.get(0).getId(), "UPI");
        assertEquals(InvoiceStatus.PAID, paid.getStatus());
        assertEquals("UPI", paid.getPaymentMethod());
    }
}
