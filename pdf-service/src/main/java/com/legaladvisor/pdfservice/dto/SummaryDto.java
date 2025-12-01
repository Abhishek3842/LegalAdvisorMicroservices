package com.legaladvisor.pdfservice.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SummaryDto {
    private String jobId;
    private String summaryShort;
    private String summaryLong;
    private String[] keyPoints;
    private String riskAssessment;
    private String audioUrl;
}
