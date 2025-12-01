package com.legaladvisor.queriesservice.feign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;

@FeignClient(name = "lawyer-service", url = "http://localhost:8085")
public interface LawyerClient {
    @GetMapping("/api/lawyer/all")
    List<Map<String, Object>> getAllLawyers();
}