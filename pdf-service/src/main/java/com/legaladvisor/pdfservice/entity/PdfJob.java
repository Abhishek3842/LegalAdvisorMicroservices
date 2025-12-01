package com.legaladvisor.pdfservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "pdf_jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PdfJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private Long complaintId;

    private String originalFileName;
    private String storagePath;
    private String status;
    private boolean paid = false;

    @Lob private String extractedText;
    @Lob private String summaryShort;
    @Lob private String summaryLong;
    @Lob private String keyPoints;
    @Lob private String riskAssessment;

    private String audioPath;

    private OffsetDateTime createdAt = OffsetDateTime.now();
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
