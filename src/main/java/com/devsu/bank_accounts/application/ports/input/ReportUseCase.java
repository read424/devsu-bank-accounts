package com.devsu.bank_accounts.application.ports.input;

import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountReportDto;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface ReportUseCase {
    PageResponse<AccountReportDto> getAccountStatement(
            String clienteCode,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            Pageable pageable);
}
