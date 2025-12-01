package com.legaladvisor.pdfservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Table(name = "document_jobs")
public class DocumentJob {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID complaintId;
    private String fileName;
    private String status; // PENDING, PROCESSING, COMPLETED, FAILED

    @Lob private String extractedText;
    @Lob private String summaryText;
    @Lob private String audioUrl;

    private OffsetDateTime createdAt = OffsetDateTime.now();
    private OffsetDateTime updatedAt = OffsetDateTime.now();
}
