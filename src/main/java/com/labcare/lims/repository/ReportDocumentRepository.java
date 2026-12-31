package com.labcare.lims.repository;

import com.labcare.lims.model.ReportDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportDocumentRepository extends JpaRepository<ReportDocument, Long> {
    List<ReportDocument> findByOrderId(Long orderId);
}
