package com.legaladvisor.paymentservice.dto;
import lombok.Data;
import org.jetbrains.annotations.NotNull;


@Data
public class PaymentRequestDto {
    @NotNull
    private Long complaintId;
    @NotNull
    private String userId;
    @NotNull
    private Double amount;
    private String currency = "usd";
    private String description;
}
