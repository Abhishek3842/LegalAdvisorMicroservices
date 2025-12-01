package com.legaladvisor.pdfservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@FeignClient(name = "queries-service")
public interface QueriesClient {
    @PutMapping ("/api/complaints/{id}/pdf-job")
    void updatePdfJobId(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> body
    );

    @PostMapping("/api/complaints/pdf-completed")
    void pdfJobCompleted(@RequestBody Map<String,Object> body);

}
