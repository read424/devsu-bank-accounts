package com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions;

public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
