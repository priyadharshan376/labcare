package com.labcare.lims.service;

import com.labcare.lims.exception.BadRequestException;
import com.labcare.lims.exception.ResourceNotFoundException;
import com.labcare.lims.model.ReportDocument;
import com.labcare.lims.model.TestOrder;
import com.labcare.lims.repository.ReportDocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class ReportStorageService {

    private final Path uploadRoot;
    private final ReportDocumentRepository reportRepo;
    private final TestOrderService orderService;

    public ReportStorageService(
            @Value("${labcare.storage.upload-dir:uploads}") String uploadDir,
            ReportDocumentRepository reportRepo,
            TestOrderService orderService) throws IOException {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadRoot);
        this.reportRepo = reportRepo;
        this.orderService = orderService;
    }

    public ReportDocument store(Long orderId, MultipartFile file, String actorEmail) throws IOException {
        if (file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        TestOrder order = orderService.getById(orderId);
        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "report.pdf");
        String storedName = UUID.randomUUID() + "_" + Paths.get(originalName).getFileName().toString();
        Path target = uploadRoot.resolve(storedName).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new BadRequestException("Invalid file path");
        }

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        ReportDocument doc = new ReportDocument();
        doc.setOrder(order);
        doc.setFileName(originalName);
        doc.setContentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        doc.setStoragePath(storedName);
        doc.setFileSize(file.getSize());
        doc.setUploadedByEmail(actorEmail);
        return reportRepo.save(doc);
    }

    public List<ReportDocument> listByOrder(Long orderId) {
        return reportRepo.findByOrderId(orderId);
    }

    public ReportDocument getDocument(Long id) {
        return reportRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + id));
    }

    public Resource loadAsResource(ReportDocument doc) throws IOException {
        Path filePath = uploadRoot.resolve(doc.getStoragePath()).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            throw new ResourceNotFoundException("Report file not found on disk");
        }
        return resource;
    }
}
