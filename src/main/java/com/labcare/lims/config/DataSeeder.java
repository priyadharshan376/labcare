package com.labcare.lims.config;

import com.labcare.lims.model.LabTestCatalog;
import com.labcare.lims.model.Role;
import com.labcare.lims.model.User;
import com.labcare.lims.repository.LabTestCatalogRepository;
import com.labcare.lims.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepo;
    private final LabTestCatalogRepository testRepo;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository userRepo, LabTestCatalogRepository testRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.testRepo = testRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        seedUser("LabCare Admin", "admin@labcare.local", "Admin@123", Role.ADMIN);
        seedUser("Dr. Ananya Rao", "doctor@labcare.local", "Doctor@123", Role.DOCTOR);
        seedUser("Karthik Tech", "tech@labcare.local", "Tech@123", Role.TECHNICIAN);
        seedUser("Front Desk", "reception@labcare.local", "Reception@123", Role.RECEPTIONIST);

        seedTest("CBC", "Complete Blood Count", "Hematology", new BigDecimal("450.00"), "WBC 4.5-11.0 x10^9/L", 6);
        seedTest("LIPID", "Lipid Profile", "Biochemistry", new BigDecimal("750.00"), "Total Cholesterol < 200 mg/dL", 12);
        seedTest("HBA1C", "HbA1c (Glycated Hemoglobin)", "Diabetes", new BigDecimal("600.00"), "< 5.7%", 12);
        seedTest("TSH", "Thyroid Stimulating Hormone", "Endocrinology", new BigDecimal("500.00"), "0.4 - 4.0 mIU/L", 24);
    }

    private void seedUser(String name, String email, String rawPass, Role role) {
        if (userRepo.existsByEmail(email)) return;
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(rawPass));
        u.setRole(role);
        userRepo.save(u);
    }

    private void seedTest(String code, String name, String cat, BigDecimal price, String range, int hours) {
        if (testRepo.findByCode(code).isPresent()) return;
        LabTestCatalog t = new LabTestCatalog();
        t.setCode(code);
        t.setName(name);
        t.setCategory(cat);
        t.setPrice(price);
        t.setReferenceRange(range);
        t.setTurnaroundHours(hours);
        testRepo.save(t);
    }
}
