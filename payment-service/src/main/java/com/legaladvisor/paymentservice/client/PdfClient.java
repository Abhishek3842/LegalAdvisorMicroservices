package com.legaladvisor.paymentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;
import java.util.UUID;

@FeignClient(name = "pdf-service", url = "http://localhost:8083")
public interface PdfClient {
    @PostMapping("/api/documents/mark-paid/{jobId}")
    void markPaid(@PathVariable UUID jobId, @RequestBody Map<String,Object> payload);
}