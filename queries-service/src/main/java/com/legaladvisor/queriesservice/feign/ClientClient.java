package com.legaladvisor.queriesservice.feign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;

@FeignClient(name = "client-service", url = "http://localhost:8085")
public interface ClientClient {
    @GetMapping("/api/client/get-allClients")
    List<Map<String, Object>> getAllClients();
}
