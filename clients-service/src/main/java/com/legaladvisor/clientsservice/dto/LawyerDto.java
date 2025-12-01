package com.legaladvisor.clientsservice.dto;

import lombok.Data;

@Data
public class LawyerDto {
    private Long id;
    private String fullName;
    private String specialization;
    private int experience;
    private double rating;
}
