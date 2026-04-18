package com.paystream.payment_processor.controller;

import com.paystream.payment_processor.entity.PaymentOutcome;
import com.paystream.payment_processor.repository.PaymentOutcomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportsController {

    private final PaymentOutcomeRepository outcomeRepository;

    // GET /api/reports/summary
    @GetMapping("/reports/summary")
    public Map<String, Object> getSummary() {
        return Map.of(
                "totalProcessed",
                outcomeRepository.countByStatus("PROCESSED"),
                "totalHeld",
                outcomeRepository.countByStatus("HELD"),
                "totalRejected",
                outcomeRepository.countByStatus("REJECTED"),
                "totalAmountProcessed",
                outcomeRepository.sumProcessedAmount()
        );
    }

    // GET /api/reports/activity?status=HELD&page=0&size=10
    @GetMapping("/reports/activity")
    public Page<PaymentOutcome> getActivity(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {

        PageRequest pageable = PageRequest.of(page, size,
                Sort.by("processedAt").descending());

        if (status != null && !status.isBlank()) {
            return outcomeRepository.findByStatus(status, pageable);
        }
        return outcomeRepository.findAll(pageable);
    }

    // GET /api/accounts/{accountId}/history
    @GetMapping("/accounts/history")
    public List<PaymentOutcome> getHistory(
            @RequestParam String accountId) {
        return outcomeRepository
                .findByDebitAccountIdOrCreditAccountId(
                        accountId, accountId);
    }
}