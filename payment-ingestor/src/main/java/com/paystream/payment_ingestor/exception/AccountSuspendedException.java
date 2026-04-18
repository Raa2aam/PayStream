package com.paystream.payment_ingestor.exception;

public class AccountSuspendedException extends RuntimeException {
    public AccountSuspendedException(String accountId) {
        super("Account is suspended: " + accountId);
    }
}