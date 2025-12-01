package com.legaladvisor.paymentservice.controller;

import com.legaladvisor.paymentservice.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.stripe.model.Event;

@RestController
@RequestMapping("/api/webhook")
public class WebhookController {
    private final PaymentService paymentService;

    @Value("${payment.stripe.webhook-secret}")
    private String endpointSecret;

    public WebhookController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/stripe")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestHeader(name = "Stripe-Signature", required = false) String sigHeader,
            @RequestBody String payload) {
        System.out.println("🔥 WEBHOOK METHOD ENTERED");
        try {
            Event event;

            if (endpointSecret != null && !endpointSecret.isBlank()) {
                event = Webhook.constructEvent(payload, sigHeader, endpointSecret);
            } else {
                event = Event.GSON.fromJson(payload, Event.class);
            }

            System.out.println("📩 Stripe event received: " + event.getType());

            switch (event.getType()) {

                case "payment_intent.succeeded" -> {
                    System.out.println("🔥 HANDLER: payment_intent.succeeded");
                    String paymentId = extractPaymentIntentId(payload);
                    paymentService.handleStripePaid(paymentId);
                }

                case "charge.succeeded" -> {
                    System.out.println("🔥 HANDLER: charge.succeeded");
                    String paymentId = extractPaymentIntentId(payload);
                    paymentService.handleStripePaid(paymentId);
                }

                case "payment_intent.payment_failed" -> {
                    System.out.println("❌ HANDLER: payment_intent.payment_failed");
                    String paymentId = extractPaymentIntentId(payload);
                    paymentService.handleStripeFailed(paymentId);
                }

                default -> {
                    System.out.println("⚠️ EVENT IGNORED: " + event.getType());
                }
            }
            return ResponseEntity.ok("{\"received\":true}");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Webhook error");
        }
    }

    private String extractPaymentIntentId(String payload) {
        try {
            return new com.google.gson.JsonParser()
                    .parse(payload)
                    .getAsJsonObject()
                    .getAsJsonObject("data")
                    .getAsJsonObject("object")
                    .get("id").getAsString();
        } catch (Exception e) {
            return null;
        }

    }
    @GetMapping("/debug")
    public String debug() {
        System.out.println("🔥 DEBUG HIT");
        return "debug-ok";
    }
    @GetMapping("/test-success/{pi}")
    public String testSuccess(@PathVariable String pi) {
        paymentService.handleStripePaid(pi);
        return "OK";
    }
}
