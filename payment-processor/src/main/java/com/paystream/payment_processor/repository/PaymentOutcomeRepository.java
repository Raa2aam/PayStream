package com.paystream.payment_processor.repository;

import com.paystream.payment_processor.entity.PaymentOutcome;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentOutcomeRepository
        extends JpaRepository<PaymentOutcome, Long> {

    List<PaymentOutcome> findByDebitAccountIdOrCreditAccountId(
            String debitAccountId, String creditAccountId);

    List<PaymentOutcome> findByStatus(String status);

    Page<PaymentOutcome> findByStatus(String status, Pageable pageable);

    Page<PaymentOutcome> findByDebitAccountIdOrCreditAccountId(
            String debitAccountId, String creditAccountId, Pageable pageable);

    @Query("SELECT COUNT(p) FROM PaymentOutcome p WHERE p.status = :status")
    long countByStatus(String status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM PaymentOutcome p " +
            "WHERE p.status = 'PROCESSED'")
    java.math.BigDecimal sumProcessedAmount();
}