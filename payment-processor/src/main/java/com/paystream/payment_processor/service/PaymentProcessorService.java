package com.paystream.payment_processor.service;

import com.paystream.payment_processor.dto.PaymentEvent;
import com.paystream.payment_processor.entity.PaymentOutcome;
import com.paystream.payment_processor.repository.PaymentOutcomeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProcessorService {

    private final PaymentOutcomeRepository outcomeRepository;
    private final MetricsService metricsService;

    private static final BigDecimal HELD_THRESHOLD =
            new BigDecimal("250000.00");

    @KafkaListener(
            topics = "payments.submitted",
            groupId = "payment-processor-group"
    )
    public void processPayment(PaymentEvent event, Acknowledgment ack) {

        long startTime = System.currentTimeMillis();

        try {
            log.info("Processing payment {}", event.getPaymentId());

            // Apply business rule — amount > £250,000 = HELD
            String status = event.getAmount()
                    .compareTo(HELD_THRESHOLD) > 0 ? "HELD" : "PROCESSED";

            long processingTimeMs = System.currentTimeMillis() - startTime;

            // Save outcome to MySQL
            PaymentOutcome outcome = PaymentOutcome.builder()
                    .paymentId(event.getPaymentId())
                    .debitAccountId(event.getDebitAccountId())
                    .creditAccountId(event.getCreditAccountId())
                    .amount(event.getAmount())
                    .currency(event.getCurrency())
                    .status(status)
                    .processedAt(Instant.now())
                    .processingTimeMs(processingTimeMs)
                    .build();

            outcomeRepository.save(outcome);

            // Update live counters
            if ("HELD".equals(status)) {
                metricsService.recordHeld(processingTimeMs);
            } else {
                metricsService.recordProcessed(processingTimeMs);
            }

            log.info("Payment {} → {} in {}ms",
                    event.getPaymentId(), status, processingTimeMs);

            // Commit offset ONLY after DB write succeeds
            // If DB fails, message will be retried
            ack.acknowledge();

        } catch (Exception e) {
            log.error("Failed to process payment {}",
                    event.getPaymentId(), e);
            // Do not ack — Kafka will retry this message
        }
    }
}