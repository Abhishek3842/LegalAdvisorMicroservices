package com.legaladvisor.pdfservice.feign;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "pdf-service")
public interface PdfClient {
    @PostMapping("/api/documents/unlock/{jobId}")
    String unlock(@PathVariable String jobId);
}
