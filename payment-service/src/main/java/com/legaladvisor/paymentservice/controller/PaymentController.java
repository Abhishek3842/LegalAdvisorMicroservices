package com.legaladvisor.paymentservice.controller;

import com.legaladvisor.paymentservice.dto.PaymentRequestDto;
import com.legaladvisor.paymentservice.dto.PaymentResponseDto;
import com.legaladvisor.paymentservice.entity.PaymentRecord;
import com.legaladvisor.paymentservice.service.PaymentService;
import com.stripe.exception.StripeException;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Create a payment (returns Stripe client secret)
    @PostMapping("/create")
    public ResponseEntity<PaymentResponseDto> createPayment(@Validated @RequestBody PaymentRequestDto req) throws StripeException {
        Map<String, Object> r = paymentService.createPayment(req);
        PaymentResponseDto resp = new PaymentResponseDto(
                (String) r.get("paymentIntentId"),
                (String) r.get("clientSecret"),
                (String) r.get("status")
        );
        return ResponseEntity.ok(resp);
    }

    // Simple health check
    @GetMapping("/test")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Payment service is running ✅");
    }

}
