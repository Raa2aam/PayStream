package com.paystream.payment_ingestor.exception;

public class DuplicatePaymentException extends RuntimeException {
    public DuplicatePaymentException(String paymentId) {
        super("Duplicate payment ID — request already accepted: " + paymentId);
    }
}