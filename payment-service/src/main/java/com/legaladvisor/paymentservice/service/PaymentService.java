package com.legaladvisor.paymentservice.service;

import com.legaladvisor.paymentservice.client.PdfClient;
import com.legaladvisor.paymentservice.client.QueriesClient;
import com.legaladvisor.paymentservice.dto.PaymentRequestDto;
import com.legaladvisor.paymentservice.entity.PaymentRecord;
import com.legaladvisor.paymentservice.repository.PaymentRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
@Service

public class PaymentService {
    private final StripeService stripeService;
    private final PaymentRepository repository;
    private final QueriesClient queriesClient;

    public PaymentService(StripeService stripeService, PaymentRepository repository, QueriesClient queriesClient) {
        this.stripeService = stripeService;
        this.repository = repository;
        this.queriesClient = queriesClient;
    }

    @Transactional
    public Map<String, Object> createPayment(PaymentRequestDto req) throws StripeException {
        PaymentIntent intent = stripeService.createPaymentIntent(req.getAmount(), req.getCurrency(), req.getDescription());

        PaymentRecord rec = new PaymentRecord();
        rec.setComplaintId(req.getComplaintId());
        rec.setUserId(req.getUserId());
        rec.setAmount(req.getAmount());
        rec.setCurrency(req.getCurrency());
        rec.setDescription(req.getDescription());
        rec.setStripePaymentIntentId(intent.getId());
        rec.setStatus(intent.getStatus());
        rec.setCreatedAt(Instant.now());
        rec.setUpdatedAt(Instant.now());

        repository.save(rec);

        Map<String, Object> ret = new HashMap<>();
        ret.put("paymentId", rec.getId());
        ret.put("paymentIntentId", intent.getId());
        ret.put("clientSecret", intent.getClientSecret());
        ret.put("status", intent.getStatus());
        return ret;
    }

    public void handleStripePaid(String paymentIntentId) {
        repository.findByStripePaymentIntentId(paymentIntentId).ifPresent(rec -> {
            rec.setStatus("PAID");
            rec.setUpdatedAt(Instant.now());
            repository.save(rec);

            Map<String, Object> body = new HashMap<>();
            body.put("complaintId", rec.getComplaintId());
            body.put("paid", true);
            body.put("paymentId", rec.getStripePaymentIntentId());
            try {
                queriesClient.paymentCallback(body);
            } catch (Exception e) {
                System.err.println("Failed to call queries-service: " + e.getMessage());
            }
        });
    }

    public void handleStripeFailed(String paymentIntentId) {
        repository.findByStripePaymentIntentId(paymentIntentId).ifPresent(rec -> {
            rec.setStatus("FAILED");
            rec.setUpdatedAt(Instant.now());
            repository.save(rec);
        });
    }

}
