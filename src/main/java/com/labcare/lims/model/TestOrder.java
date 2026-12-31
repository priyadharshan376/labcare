package com.labcare.lims.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "test_orders")
public class TestOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id")
    private Patient patient;

    @ManyToOne(optional = false)
    @JoinColumn(name = "test_id")
    private LabTestCatalog test;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.ORDERED;

    private String resultValue;
    private String notes;
    private String orderedByEmail;
    private String technicianEmail;
    private String verifiedByEmail;

    @Column(nullable = false, updatable = false)
    private Instant orderedAt = Instant.now();

    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public LabTestCatalog getTest() { return test; }
    public void setTest(LabTestCatalog test) { this.test = test; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public String getResultValue() { return resultValue; }
    public void setResultValue(String resultValue) { this.resultValue = resultValue; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getOrderedByEmail() { return orderedByEmail; }
    public void setOrderedByEmail(String orderedByEmail) { this.orderedByEmail = orderedByEmail; }
    public String getTechnicianEmail() { return technicianEmail; }
    public void setTechnicianEmail(String technicianEmail) { this.technicianEmail = technicianEmail; }
    public String getVerifiedByEmail() { return verifiedByEmail; }
    public void setVerifiedByEmail(String verifiedByEmail) { this.verifiedByEmail = verifiedByEmail; }
    public Instant getOrderedAt() { return orderedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
