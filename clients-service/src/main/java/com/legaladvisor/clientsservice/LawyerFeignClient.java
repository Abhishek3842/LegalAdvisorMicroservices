package com.legaladvisor.clientsservice;

import com.legaladvisor.clientsservice.dto.LawyerDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@FeignClient(name = "lawyers-service")
public interface LawyerFeignClient {
    @GetMapping("/api/lawyer/all")
    List<LawyerDto> getAllLawyers();
}
