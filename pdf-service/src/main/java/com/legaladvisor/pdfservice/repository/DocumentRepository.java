package com.legaladvisor.pdfservice.repository;

import com.legaladvisor.pdfservice.entity.DocumentJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentRepository extends JpaRepository<DocumentJob, UUID> {

}
