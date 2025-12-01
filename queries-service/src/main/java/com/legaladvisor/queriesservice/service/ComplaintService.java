package com.legaladvisor.queriesservice.service;

import com.legaladvisor.queriesservice.feign.PdfClient;
import com.legaladvisor.queriesservice.model.Complaint;
import com.legaladvisor.queriesservice.repository.ComplaintRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ComplaintService {
    private final ComplaintRepository repo;
    private final PdfClient pdfClient; // Feign client

    // called by payment callback with complaint.jobId
    public void unlockPdf(String complaintJobId) {
        Complaint c = repo.findByPdfJobId(complaintJobId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

// Ensure pdfJobId exists
        String pdfJobId = c.getPdfJobId();
        if (pdfJobId == null) {
            throw new RuntimeException("PDF Job ID not linked for complaint jobId: " + complaintJobId);
        }

// Mark complaint paid
        c.setPaid(true);
        repo.save(c);

// Call PDF service to unlock summary/audio using pdfJobId
        pdfClient.unlock(pdfJobId);
    }

    // called by PATCH /{id}/pdf-job to link pdf job id
    public void updatePdfJobId(Long complaintId, String pdfJobId) {
        Complaint c = repo.findById(complaintId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        c.setPdfJobId(pdfJobId);
        repo.save(c);
    }
}
