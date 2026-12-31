package com.labcare.lims.controller;

import com.labcare.lims.dto.OrderDtos.CreateOrderRequest;
import com.labcare.lims.dto.OrderDtos.UpdateOrderRequest;
import com.labcare.lims.model.TestOrder;
import com.labcare.lims.service.TestOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class TestOrderController {

    private final TestOrderService orderService;

    public TestOrderController(TestOrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR')")
    public TestOrder create(@Valid @RequestBody CreateOrderRequest request, Authentication auth) {
        return orderService.createOrder(request, auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR','TECHNICIAN','PATIENT')")
    public List<TestOrder> list(@RequestParam(required = false) Long patientId) {
        return orderService.listAll(patientId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR','TECHNICIAN','PATIENT')")
    public TestOrder getById(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','TECHNICIAN')")
    public TestOrder update(@PathVariable Long id,
                            @RequestBody UpdateOrderRequest request,
                            Authentication auth) {
        boolean isDoctorOrAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_DOCTOR") || a.getAuthority().equals("ROLE_ADMIN"));
        return orderService.updateOrder(id, request, auth.getName(), isDoctorOrAdmin);
    }
}
