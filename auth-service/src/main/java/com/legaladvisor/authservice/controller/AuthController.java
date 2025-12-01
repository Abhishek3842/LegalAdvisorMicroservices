package com.legaladvisor.authservice.controller;


import com.legaladvisor.authservice.Security.JwtUtil;
import com.legaladvisor.authservice.domain.User;
import com.legaladvisor.authservice.dto.LoginDto;
import com.legaladvisor.authservice.dto.LoginResponse;
import com.legaladvisor.authservice.dto.SignUpDto;
import com.legaladvisor.authservice.repo.UserRepository;
import com.legaladvisor.authservice.util.PasswordUtil;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;
    private final RestTemplate restTemplate;

    public AuthController(UserRepository userRepo, JwtUtil jwtUtil, RestTemplate restTemplate) {
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
        this.restTemplate = restTemplate;
    }

    // ✅ SIGNUP ENDPOINT
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignUpDto dto) {
        if (userRepo.findByEmail(dto.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
        }

        // Save the user
        User u = new User();
        u.setEmail(dto.getEmail());
        u.setPasswordHash(PasswordUtil.hash(dto.getPassword()));
        u.setRole(dto.getRole());
        u.setFullName(dto.getFullName());
        userRepo.save(u);

        // ✅ If lawyer, auto-create profile in lawyer-service
        if ("LAWYER".equalsIgnoreCase(dto.getRole())) {
            try {
                String lawyerServiceUrl = "http://lawyers-service:8088/api/lawyers/register-lawyer";

                Map<String, Object> lawyerProfile = Map.of(
                        "fullName", dto.getFullName(),
                        "email", dto.getEmail(),
                        "specialization", "General",
                        "experienceYears", 0,
                        "available", true,
                        "rating", 0.0,
                        "bio", "Newly registered lawyer"
                );

                restTemplate.postForEntity(lawyerServiceUrl, lawyerProfile, Void.class);
                System.out.println("✅ Lawyer profile created in lawyer-service");
            } catch (Exception e) {
                System.out.println("⚠️ Failed to create lawyer profile: " + e.getMessage());
            }
        }

        // ✅ If user, auto-create profile in client-service
        else if ("USER".equalsIgnoreCase(dto.getRole())) {
            try {
                WebClient.create("http://clients-service:8087")
                        .post()
                        .uri("/api/client/register-client")
                        .bodyValue(Map.of(
                                "fullName", u.getFullName(),
                                "email", u.getEmail()
                        ))
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
                System.out.println("✅ Client profile created successfully in client-service");
            } catch (Exception e) {
                System.err.println("⚠️ Failed to create client profile: " + e.getMessage());
            }
        }

        return ResponseEntity.status(HttpStatus.CREATED).body("User created successfully");
    }

    // ✅ LOGIN ENDPOINT
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginDto dto) throws Exception {
        var userOpt = userRepo.findByEmail(dto.getEmail());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var user = userOpt.get();
        if (!PasswordUtil.matches(dto.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String token = jwtUtil.createAccessToken(user.getId().toString(), user.getRole());
        return ResponseEntity.ok(new LoginResponse(token));
    }

    // ✅ TEST ENDPOINT
    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Auth service is reachable ✅");
    }
}
