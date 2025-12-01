package com.legaladvisor.lawyersservice.repository;

import com.legaladvisor.lawyersservice.entity.Lawyer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LawyerRepository extends JpaRepository<Lawyer,Long> {
    List<Lawyer> findBySpecializationContainingIgnoreCase(String specialization);
}
