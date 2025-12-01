package com.legaladvisor.paymentservice.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.Map;

@FeignClient(name = "queries-service", url = "http://localhost:8090")
public interface QueriesClient {
    @PutMapping("/api/complaints/payment-callback")
    void paymentCallback(@RequestBody Map<String, Object> body);
}
