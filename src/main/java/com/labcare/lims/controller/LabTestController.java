package com.labcare.lims.controller;

import com.labcare.lims.dto.LabTestDtos.LabTestRequest;
import com.labcare.lims.model.LabTestCatalog;
import com.labcare.lims.service.LabTestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tests")
public class LabTestController {

    private final LabTestService labTestService;

    public LabTestController(LabTestService labTestService) {
        this.labTestService = labTestService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public LabTestCatalog create(@Valid @RequestBody LabTestRequest request) {
        return labTestService.create(request);
    }

    @GetMapping
    public List<LabTestCatalog> listActive() {
        return labTestService.listActive();
    }

    @GetMapping("/{id}")
    public LabTestCatalog getById(@PathVariable Long id) {
        return labTestService.getById(id);
    }
}
