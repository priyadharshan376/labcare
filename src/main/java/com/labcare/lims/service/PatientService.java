package com.labcare.lims.service;

import com.labcare.lims.dto.PatientDtos.PatientRequest;
import com.labcare.lims.exception.ResourceNotFoundException;
import com.labcare.lims.model.Patient;
import com.labcare.lims.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public Patient create(PatientRequest req) {
        Patient p = new Patient();
        applyRequest(p, req);
        return patientRepository.save(p);
    }

    public List<Patient> list(String query) {
        if (query == null || query.isBlank()) {
            return patientRepository.findAll();
        }
        return patientRepository.findByFullNameContainingIgnoreCaseOrPhoneContaining(query, query);
    }

    public Patient getById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found: " + id));
    }

    public Patient update(Long id, PatientRequest req) {
        Patient p = getById(id);
        applyRequest(p, req);
        return patientRepository.save(p);
    }

    private void applyRequest(Patient p, PatientRequest req) {
        p.setFullName(req.fullName());
        p.setEmail(req.email());
        p.setPhone(req.phone());
        p.setDateOfBirth(req.dateOfBirth());
        p.setGender(req.gender());
        p.setAddress(req.address());
    }
}
