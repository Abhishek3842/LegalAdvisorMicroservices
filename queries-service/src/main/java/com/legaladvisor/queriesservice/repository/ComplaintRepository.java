package com.legaladvisor.queriesservice.repository;

import com.legaladvisor.queriesservice.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComplaintRepository extends JpaRepository<Complaint,Long> {
    List<Complaint> findByStatus(String status);
    List<Complaint> findByLawyerId(Long lawyerId);
    List<Complaint> findByClientId(Long clientId);
    Optional<Complaint> findByJobId(String jobId);
    Optional<Complaint> findByPdfJobId(String pdfJobId);
}
