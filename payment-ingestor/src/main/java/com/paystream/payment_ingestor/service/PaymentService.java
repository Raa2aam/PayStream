package com.paystream.payment_ingestor.service;

import com.paystream.payment_ingestor.dto.PaymentEvent;
import com.paystream.payment_ingestor.dto.PaymentRequest;
import com.paystream.payment_ingestor.entity.Account;
import com.paystream.payment_ingestor.exception.AccountNotFoundException;
import com.paystream.payment_ingestor.exception.AccountSuspendedException;
import com.paystream.payment_ingestor.exception.DuplicatePaymentException;
import com.paystream.payment_ingestor.exception.ServiceUnavailableException;
import com.paystream.payment_ingestor.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final AccountRepository accountRepository;
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    private static final String TOPIC = "payments.submitted";

    // In-memory idempotency store
    // Keeps track of accepted paymentIds so we can detect duplicates
    // In production this would be Redis — for hackathon this is sufficient
    private final Set<String> acceptedPaymentIds =
            ConcurrentHashMap.newKeySet();

    public UUID processPayment(PaymentRequest request) {

        String paymentId = request.getPaymentId().toString();

        // 1 — Duplicate check
        if (acceptedPaymentIds.contains(paymentId)) {
            throw new DuplicatePaymentException(paymentId);
        }

        // 2 — Check debit account FIRST — as per judge scenario 2
        Account debit = accountRepository
                .findById(request.getDebitAccountId())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Debit account not found: "
                                + request.getDebitAccountId()));

        if ("SUSPENDED".equals(debit.getStatus())) {
            throw new AccountSuspendedException(debit.getAccountId());
        }

        // 3 — Check credit account
        Account credit = accountRepository
                .findById(request.getCreditAccountId())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Credit account not found: "
                                + request.getCreditAccountId()));

        if ("SUSPENDED".equals(credit.getStatus())) {
            throw new AccountSuspendedException(credit.getAccountId());
        }

        // 4 — Build the Kafka event
        PaymentEvent event = PaymentEvent.builder()
                .paymentId(request.getPaymentId())
                .debitAccountId(request.getDebitAccountId())
                .creditAccountId(request.getCreditAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .reference(request.getReference())
                .timestamp(request.getTimestamp())
                .acceptedAt(Instant.now())
                .build();

        // 5 — Publish to Kafka
        // Partition key = debitAccountId so all payments from the same
        // account always go to the same partition — preserves ordering
        try {
            kafkaTemplate.send(TOPIC, request.getDebitAccountId(), event)
                    .get(); // .get() makes this synchronous — we only
            // return 202 AFTER Kafka confirms receipt
        } catch (Exception e) {
            log.error("Kafka publish failed for paymentId={}", paymentId, e);
            throw new ServiceUnavailableException(
                    "Payment service temporarily unavailable");
        }

        // 6 — Mark as accepted only AFTER Kafka confirms
        acceptedPaymentIds.add(paymentId);
        log.info("Payment {} accepted and published", paymentId);

        return request.getPaymentId();
    }
}