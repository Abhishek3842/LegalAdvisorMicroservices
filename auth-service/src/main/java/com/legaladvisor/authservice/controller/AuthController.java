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

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepo, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody SignUpDto dto) {
        if (userRepo.findByEmail(dto.getEmail()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already exists");
        }
        User u = new User();
        u.setEmail(dto.getEmail());
        u.setPasswordHash(PasswordUtil.hash(dto.getPassword()));
        u.setRole(dto.getRole());
        userRepo.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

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
}
