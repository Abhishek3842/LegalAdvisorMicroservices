package com.legaladvisor.queriesservice.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Complaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long clientId;
    private Long lawyerId;

    @Column(length = 1000)
    private String description;

    private String status;
    private String jobId;   // pdf job id
    private boolean paid;
    @Column(name = "pdf_job_id")
    private String pdfJobId;

}
