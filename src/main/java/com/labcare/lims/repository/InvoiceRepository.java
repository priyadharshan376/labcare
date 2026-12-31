package com.labcare.lims.repository;

import com.labcare.lims.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByPatientId(Long patientId);
    Optional<Invoice> findByOrderId(Long orderId);
}
