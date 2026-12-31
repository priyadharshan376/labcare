package com.labcare.lims.repository;

import com.labcare.lims.model.LabTestCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LabTestCatalogRepository extends JpaRepository<LabTestCatalog, Long> {
    Optional<LabTestCatalog> findByCode(String code);
    List<LabTestCatalog> findByActiveTrue();
}
