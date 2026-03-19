package com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {
    private final int status;
    private final String message;
    private final LocalDateTime timestamp;
    private final List<String> errors;
}
