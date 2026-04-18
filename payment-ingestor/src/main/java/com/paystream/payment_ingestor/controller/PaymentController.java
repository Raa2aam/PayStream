package com.paystream.payment_ingestor.controller;

import com.paystream.payment_ingestor.dto.PaymentRequest;
import com.paystream.payment_ingestor.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitPayment(
            @Valid @RequestBody PaymentRequest request) {

        UUID paymentId = paymentService.processPayment(request);

        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(Map.of(
                        "paymentId", paymentId.toString(),
                        "status", "ACCEPTED",
                        "message", "Payment accepted and queued for processing"
                ));
    }
}