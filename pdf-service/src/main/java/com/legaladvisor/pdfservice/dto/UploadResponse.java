package com.legaladvisor.pdfservice.dto;

import lombok.*;

@Data
@AllArgsConstructor
public class UploadResponse {
    private String jobId;
    private String status;

}
