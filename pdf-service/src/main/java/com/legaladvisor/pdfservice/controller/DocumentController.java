package com.legaladvisor.pdfservice.controller;

import com.legaladvisor.pdfservice.dto.*;
import com.legaladvisor.pdfservice.entity.DocumentJob;
import com.legaladvisor.pdfservice.entity.PdfJob;
import com.legaladvisor.pdfservice.repository.DocumentRepository;
import com.legaladvisor.pdfservice.repository.PdfJobRepository;
import com.legaladvisor.pdfservice.service.DocumentService;
import com.legaladvisor.pdfservice.service.PdfProcessingService;
import com.legaladvisor.pdfservice.feign.QueriesClient;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final PdfProcessingService processingService;
    private final DocumentService documentService;
    private final DocumentRepository docRepo;
    private final PdfJobRepository repo;
    private final QueriesClient queriesClient;



    public DocumentController(
            PdfProcessingService processingService,
            DocumentService documentService,
            DocumentRepository documentRepo,
            PdfJobRepository repo,
            QueriesClient queriesClient
    ) {
        this.processingService = processingService;
        this.documentService = documentService;
        this.docRepo = documentRepo;
        this.repo = repo;
        this.queriesClient = queriesClient;
    }

    // ----------------------------
    // 1) Upload PDF
    // ----------------------------
    @PostMapping("/upload")
    public ResponseEntity<UploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("complaintId") Long complaintId
    ) throws Exception {

        // Create job and store PDF
        PdfJob job = processingService.createJobAndUpload(complaintId, file);

        // Notify queries-service
        if (complaintId != null) {
            queriesClient.updatePdfJobId(
                    complaintId,
                    Map.of(
                            "jobId", job.getId().toString(),
                            "status", job.getStatus()
                    )
            );
        }

        return ResponseEntity.ok(new UploadResponse(job.getId().toString(), job.getStatus()));
    }

    // ----------------------------
    // 2) Job status
    // ----------------------------
    @GetMapping("/job/{id}")
    public ResponseEntity<JobStatusDto> getJob(@PathVariable String id) {
        UUID uuid = UUID.fromString(id);

        return repo.findById(uuid)
                .map(j -> ResponseEntity.ok(
                        new JobStatusDto(j.getId().toString(), j.getStatus(), j.isPaid())
                ))
                .orElse(ResponseEntity.notFound().build());
    }

    // ----------------------------
    // 3) Summary response
    // ----------------------------
    @GetMapping("/summary/{id}")
    public ResponseEntity<SummaryDto> getSummary(@PathVariable String id) {
        UUID uuid = UUID.fromString(id);

        Optional<PdfJob> opt = repo.findById(uuid);
        if (opt.isEmpty()) return ResponseEntity.notFound().build();

        PdfJob j = opt.get();

        if (!"COMPLETED".equalsIgnoreCase(j.getStatus())) {
            return ResponseEntity.status(409).build();
        }

        SummaryDto summary = new SummaryDto(
                j.getId().toString(),
                j.getSummaryShort(),
                j.getSummaryLong(),
                j.getKeyPoints() == null ? new String[0] : j.getKeyPoints().split("\\n"),
                j.getRiskAssessment(),
                j.getAudioPath()
        );

        return ResponseEntity.ok(summary);
    }

//    @PostMapping("/unlock/{jobId}")
//    public ResponseEntity<String> unlock(@PathVariable String jobId) {
//
//        UUID uuid = UUID.fromString(jobId);
//
//        // 1️⃣ Get DocumentJob
//        DocumentJob job = docRepo.findById(uuid)
//                .orElseThrow(() -> new RuntimeException("Job not found: " + jobId));
//
//        // 2️⃣ Update DocumentJob status
//        job.setStatus("COMPLETED");
//        docRepo.save(job);
//
//        // 3️⃣ Create PdfJob entry from DocumentJob
//        PdfJob pdf = PdfJob.builder()
//                // Primary key auto-generated → don't set id
//                .complaintId(job.getComplaintId())
//                .originalFileName(job.getFileName())
//                .storagePath(null)                        // You can set if available
//                .status("UNLOCKED")
//                .paid(true)
//
//                .extractedText(job.getExtractedText())
//                .summaryShort(job.getSummaryText())
//                .summaryLong(job.getSummaryText())
//                .keyPoints(null)                         // If you have key points later
//                .riskAssessment(null)                    // If you generate later
//                .audioPath(job.getAudioUrl())
//
//                .createdAt(OffsetDateTime.now())
//                .updatedAt(OffsetDateTime.now())
//                .build();
//
//        repo.save(pdf);
//
//        return ResponseEntity.ok("unlocked");
//    }

    @PostMapping("/unlock/{jobId}")
    public ResponseEntity<String> unlock(@PathVariable String jobId) {

        UUID uuid = UUID.fromString(jobId); // Convert String → UUID

        PdfJob job = repo.findById(uuid)
                .orElseThrow(() -> new RuntimeException("PdfJob not found: " + jobId));

        job.setPaid(true);
        job.setStatus("UNLOCKED");
        job.setUpdatedAt(OffsetDateTime.now());

        repo.save(job);

        return ResponseEntity.ok("unlocked");
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("✅ PDF Service is running fine!");
    }

}
