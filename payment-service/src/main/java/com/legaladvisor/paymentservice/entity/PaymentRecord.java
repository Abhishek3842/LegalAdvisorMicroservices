package com.legaladvisor.paymentservice.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Data
public class PaymentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long complaintId;
    private String userId;
    private Double amount;
    private String currency;
    private String description;

    private String stripePaymentIntentId;
    private String status; // CREATED, REQUIRES_PAYMENT_METHOD, PAID, FAILED

    private Instant createdAt = Instant.now();
    private Instant updatedAt;
}
