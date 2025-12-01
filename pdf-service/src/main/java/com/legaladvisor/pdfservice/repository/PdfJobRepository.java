package com.legaladvisor.pdfservice.repository;

import com.legaladvisor.pdfservice.entity.PdfJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PdfJobRepository extends JpaRepository<PdfJob, UUID> {
}
