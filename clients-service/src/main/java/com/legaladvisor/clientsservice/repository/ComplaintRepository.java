package com.legaladvisor.clientsservice.repository;

import com.legaladvisor.clientsservice.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint,Long> {
}
