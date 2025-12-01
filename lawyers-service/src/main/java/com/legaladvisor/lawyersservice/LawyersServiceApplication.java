package com.legaladvisor.lawyersservice;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
@EnableDiscoveryClient
public class LawyersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LawyersServiceApplication.class, args);
    }

}
