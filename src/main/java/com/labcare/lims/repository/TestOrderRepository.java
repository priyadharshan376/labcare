package com.labcare.lims.repository;

import com.labcare.lims.model.OrderStatus;
import com.labcare.lims.model.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TestOrderRepository extends JpaRepository<TestOrder, Long> {
    List<TestOrder> findByPatientId(Long patientId);
    List<TestOrder> findByStatus(OrderStatus status);
}
