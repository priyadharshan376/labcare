package com.labcare.lims.service;

import com.labcare.lims.dto.LabTestDtos.LabTestRequest;
import com.labcare.lims.exception.BadRequestException;
import com.labcare.lims.exception.ResourceNotFoundException;
import com.labcare.lims.model.LabTestCatalog;
import com.labcare.lims.repository.LabTestCatalogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LabTestService {

    private final LabTestCatalogRepository repo;

    public LabTestService(LabTestCatalogRepository repo) {
        this.repo = repo;
    }

    public LabTestCatalog create(LabTestRequest req) {
        if (repo.findByCode(req.code()).isPresent()) {
            throw new BadRequestException("Test code already exists: " + req.code());
        }
        LabTestCatalog test = new LabTestCatalog();
        test.setCode(req.code().toUpperCase());
        test.setName(req.name());
        test.setCategory(req.category());
        test.setPrice(req.price());
        test.setReferenceRange(req.referenceRange());
        if (req.turnaroundHours() != null) {
            test.setTurnaroundHours(req.turnaroundHours());
        }
        return repo.save(test);
    }

    public List<LabTestCatalog> listActive() {
        return repo.findByActiveTrue();
    }

    public LabTestCatalog getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lab test not found: " + id));
    }
}
