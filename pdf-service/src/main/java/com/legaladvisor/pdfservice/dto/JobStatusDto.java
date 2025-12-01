package com.legaladvisor.pdfservice.dto;
import lombok.*;

@Data
@AllArgsConstructor
public class JobStatusDto {
    private String jobId;
    private String status;
    private boolean paid;
}
