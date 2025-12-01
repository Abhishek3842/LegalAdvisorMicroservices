package com.legaladvisor.paymentservice.dto;

import lombok.Data;

@Data
public class PaymentWebhookDto {
    private String orderId;
    private String paymentId;
    private String status;
}
