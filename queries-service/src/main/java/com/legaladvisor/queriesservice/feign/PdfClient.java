package com.legaladvisor.queriesservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.UUID;

@FeignClient(name = "pdf-service", url = "http://localhost:8085")

public interface PdfClient {
    @GetMapping("/api/documents/summary/{id}")
    String getSummary(@PathVariable("id") UUID id);
    @PostMapping("/api/documents/unlock/{jobId}")
    String unlock(@PathVariable("jobId") String jobId);
}
