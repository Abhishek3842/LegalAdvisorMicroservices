package com.legaladvisor.pdfservice.service;
import com.legaladvisor.pdfservice.entity.DocumentJob;
import com.legaladvisor.pdfservice.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private final DocumentRepository repo;
    private final DocumentProcessingService processingService;



    public DocumentJob createJob(MultipartFile file, UUID complaintId, UUID uploaderId) throws IOException {

        DocumentJob job = DocumentJob.builder()
                .fileName(file.getOriginalFilename())
                .status("PENDING")
                .complaintId(complaintId)
                .build();

        job = repo.save(job);

        byte[] fileBytes = file.getBytes();
        processingService.processAsync(job.getId(), fileBytes);

        return job;
    }
}
