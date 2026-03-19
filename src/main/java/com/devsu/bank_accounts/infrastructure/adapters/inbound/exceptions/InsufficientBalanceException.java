package com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
