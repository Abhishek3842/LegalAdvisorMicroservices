package com.legaladvisor.lawyersservice.controller;

import com.legaladvisor.lawyersservice.entity.Lawyer;
import com.legaladvisor.lawyersservice.repository.LawyerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lawyer")
public class LawyerController {
    private final LawyerRepository lawyerRepository;

    // ✅ Single constructor
    public LawyerController(LawyerRepository lawyerRepository) {
        this.lawyerRepository = lawyerRepository;
    }

    // ✅ Get all lawyers
    @GetMapping("/all")
    public List<Lawyer> getAllLawyers() {
        return lawyerRepository.findAll();
    }

    // ✅ Add lawyer
    @PostMapping("/add")
    public Lawyer addLawyer(@RequestBody Lawyer lawyer) {
        return lawyerRepository.save(lawyer);
    }

    // ✅ Simple test endpoint
    @GetMapping("/test")
    public String test() {
        return "Lawyer Service is reachable ✅";
    }
    @PostMapping("/register-lawyer")
    public ResponseEntity<Lawyer> registerLawyer(@RequestBody Lawyer lawyer) {
        Lawyer saved = lawyerRepository.save(lawyer);
        return ResponseEntity.ok(saved);
    }
}
