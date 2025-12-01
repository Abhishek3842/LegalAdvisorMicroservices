package com.legaladvisor.clientsservice.controller;

import com.legaladvisor.clientsservice.LawyerFeignClient;
import com.legaladvisor.clientsservice.dto.LawyerDto;
import com.legaladvisor.clientsservice.entity.Client;
import com.legaladvisor.clientsservice.entity.Complaint;
import com.legaladvisor.clientsservice.repository.ClientRepository;
import com.legaladvisor.clientsservice.repository.ComplaintRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client")
public class ClientController {
    private final ClientRepository repo;
    private final LawyerFeignClient lawyerFeignClient;
    private final ComplaintRepository complaintRepo;

    public ClientController(ClientRepository repo, LawyerFeignClient lawyerFeignClient, ComplaintRepository complaintRepo) {
        this.repo = repo;
        this.lawyerFeignClient = lawyerFeignClient;
        this.complaintRepo = complaintRepo;
    }



    @PostMapping("/add")
    public Client addClient(@RequestBody Client client) {
        return repo.save(client);
    }

    @GetMapping("/lawyers")
    public List<LawyerDto> getAvailableLawyers() {
        return lawyerFeignClient.getAllLawyers();
    }

    @PostMapping("/assign")
    public Complaint assignLawyer(@RequestParam Long clientId, @RequestParam Long lawyerId, @RequestBody String desc) {
        Complaint complaint = Complaint.builder()
                .clientId(clientId)
                .lawyerId(lawyerId)
                .description(desc)
                .status("PENDING")
                .build();
        return complaintRepo.save(complaint);
    }
    @GetMapping("/test")
    public String test() {
        return "Client Service is reachable ✅";
    }


    // ✅ Called by auth-service when a new USER signs up
    @PostMapping("/register-client")
    public ResponseEntity<String> registerClient(@RequestBody Client client) {
        repo.save(client);
        return ResponseEntity.ok("Client profile created successfully ✅");
    }

    // For testing
    @GetMapping("/get-allClients")
    public ResponseEntity<List<Client>> getAllClients() {
        return ResponseEntity.ok(repo.findAll());
    }
}
