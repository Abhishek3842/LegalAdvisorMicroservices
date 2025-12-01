package com.legaladvisor.queriesservice.feign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;

@FeignClient(name = "queries-service", url = "http://localhost:8090")
public interface ComplaintClient {
    @GetMapping("/api/complaints/all-complaints")
    List<Map<String, Object>> getAllComplaints();
}
