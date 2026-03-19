package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.resource;

import com.devsu.bank_accounts.application.ports.input.ReportUseCase;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountReportDto;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReportController {

    private final ReportUseCase reportUseCase;

    @GetMapping
    public ResponseEntity<PageResponse<AccountReportDto>> getAccountStatement(
            @RequestParam String clienteCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fecha"));

        return ResponseEntity.ok(
                reportUseCase.getAccountStatement(clienteCode, fechaInicio, fechaFin, pageable));
    }
}
