package com.legaladvisor.queriesservice.controller;

import com.legaladvisor.queriesservice.feign.ClientClient;
import com.legaladvisor.queriesservice.feign.ComplaintClient;
import com.legaladvisor.queriesservice.feign.LawyerClient;
import com.legaladvisor.queriesservice.model.Complaint;
import com.legaladvisor.queriesservice.repository.ComplaintRepository;
import com.legaladvisor.queriesservice.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {
    private final LawyerClient lawyerClient;
    private final ClientClient clientClient;
    private final ComplaintClient complaintClient;
    private final ComplaintRepository repo;
    private final ComplaintService complaintService;



    // 🧾 Client files a new complaint
    @PostMapping("/create")
    public ResponseEntity<Complaint> createComplaint(@RequestBody Complaint c) {
        c.setStatus("PENDING");
        c.setJobId(UUID.randomUUID().toString());
        return ResponseEntity.ok(repo.save(c));
    }

    // 👀 Lawyers can view all pending complaints
    @GetMapping("/pending")
    public ResponseEntity<List<Complaint>> getPendingComplaints() {
        return ResponseEntity.ok(repo.findByStatus("PENDING"));
    }

    // ⚖️ Lawyer accepts complaint
    @PostMapping("/assign/{complaintId}")
    public ResponseEntity<Complaint> assignLawyer(
            @PathVariable Long complaintId,
            @RequestParam Long lawyerId
    ) {
        Complaint c = repo.findById(complaintId).orElseThrow();
        c.setLawyerId(lawyerId);
        c.setStatus("ASSIGNED");
        return ResponseEntity.ok(repo.save(c));
    }

    // 📜 Client or lawyer views their complaints
    @GetMapping("/by-client/{id}")
    public ResponseEntity<List<Complaint>> getClientComplaints(@PathVariable Long id) {
        return ResponseEntity.ok(repo.findByClientId(id));
    }

    @GetMapping("/by-lawyer/{id}")
    public ResponseEntity<List<Complaint>> getLawyerComplaints(@PathVariable Long id) {
        return ResponseEntity.ok(repo.findByLawyerId(id));
    }
    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        overview.put("lawyers", lawyerClient.getAllLawyers());
        overview.put("clients", clientClient.getAllClients());
        overview.put("complaints", complaintClient.getAllComplaints());
        return overview;
    }
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<?> resolveComplaint(@PathVariable Long id) {
        return repo.findById(id)
                .map(c -> {
                    c.setStatus("RESOLVED");
                    repo.save(c);
                    return ResponseEntity.ok("✅ Complaint resolved successfully");
                })
                .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/all-complaints")
    public ResponseEntity<List<Complaint>> getAllComplaintsFromService() {
        return ResponseEntity.ok(repo.findAll());
    }
    @GetMapping("/lawyers")
    public ResponseEntity<List<Map<String, Object>>> getAllLawyersFromService() {
        return ResponseEntity.ok(lawyerClient.getAllLawyers());
    }
    @GetMapping("/clients")
    public ResponseEntity<List<Map<String, Object>>> getAllClientsService() {
        return ResponseEntity.ok(clientClient.getAllClients());
    }
    @PostMapping("/payment-callback")
    public ResponseEntity<String> handlePaymentCallback(@RequestBody Map<String, Object> body) {
        System.out.println("🔥 PAYMENT CALLBACK RECEIVED: " + body);

        String jobId = (String) body.get("jobId");
        Boolean valid = (Boolean) body.get("valid");

        if (jobId == null || valid == null || !valid) {
            return ResponseEntity.badRequest().body("invalid-callback");
        }

// Unlock the PDF for the user (uses complaint.jobId -> finds pdfJobId internally)
        complaintService.unlockPdf(jobId);

        return ResponseEntity.ok("callback-ok");
    }

    // PATCH to link pdf job id returned by PDF service to complaint row in complaint_db
    @PutMapping("/{id}/pdf-job")
    public ResponseEntity<String> updatePdfJobId(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String pdfJobId = body.get("jobId");
        complaintService.updatePdfJobId(id, pdfJobId);

        return ResponseEntity.ok("updated");
    }

    // ✅ Simple health check
    @GetMapping("/test")
    public String test() {
        return "Complaint Service is running ✅";
    }

}
