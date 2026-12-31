package com.labcare.lims.controller;

import com.labcare.lims.model.ReportDocument;
import com.labcare.lims.service.ReportStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportStorageService storageService;

    public ReportController(ReportStorageService storageService) {
        this.storageService = storageService;
    }

    @PostMapping("/order/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','TECHNICIAN','DOCTOR')")
    public ReportDocument upload(@PathVariable Long orderId,
                                 @RequestParam("file") MultipartFile file,
                                 Authentication auth) throws IOException {
        return storageService.store(orderId, file, auth.getName());
    }

    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR','TECHNICIAN','PATIENT')")
    public List<ReportDocument> listByOrder(@PathVariable Long orderId) {
        return storageService.listByOrder(orderId);
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR','TECHNICIAN','PATIENT')")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
        ReportDocument doc = storageService.getDocument(id);
        Resource resource = storageService.loadAsResource(doc);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .body(resource);
    }
}
