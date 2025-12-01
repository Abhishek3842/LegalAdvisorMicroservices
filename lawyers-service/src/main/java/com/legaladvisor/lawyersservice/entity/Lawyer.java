package com.legaladvisor.lawyersservice.entity;
import lombok.*;
import jakarta.persistence.*;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Lawyer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String email;
    private String specialization;
    private int experienceYears;
    private double rating;

    private boolean available;

    @Column(length = 500)
    private String bio;
}
