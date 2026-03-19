package com.devsu.bank_accounts.domain.service;

import com.devsu.bank_accounts.application.ports.input.ReportUseCase;
import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.MovementRepositoryPort;
import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.BusinessException;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountReportDto;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService implements ReportUseCase {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS");

    private final MovementRepositoryPort movementRepository;
    private final CustomerRepositoryPort customerRepository;

    @Override
    @Cacheable(
        value = "account-report",
        key = "#clienteCode + ':' + #fechaInicio + ':' + #fechaFin + ':' + #pageable.pageNumber + ':' + #pageable.pageSize"
    )
    @Transactional(readOnly = true)
    public PageResponse<AccountReportDto> getAccountStatement(
            String clienteCode,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            Pageable pageable) {

        Customer customer = customerRepository.findByClienteId(clienteCode)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado: " + clienteCode));

        LocalDateTime start = fechaInicio != null ? fechaInicio : LocalDateTime.now().minusDays(3);
        LocalDateTime end = fechaFin != null ? fechaFin : LocalDateTime.now();

        Page<Movement> movementsPage = movementRepository.findReportByClienteId(
                customer.getId(), start, end, pageable);

        List<AccountReportDto> data = movementsPage.getContent().stream()
                .map(m -> AccountReportDto.builder()
                        .fecha(m.getFecha().format(FORMATTER))
                        .cliente(customer.getFullName())
                        .nroCuenta(m.getNumeroCuenta())
                        .tipo(m.getTipoCuenta() != null ? m.getTipoCuenta().name() : null)
                        .saldoInicial(m.getSaldoInicial())
                        .estado(m.getEstado())
                        .movimiento(m.getValor())
                        .saldoDisponible(m.getSaldo())
                        .codOperacion(m.getCodeOperation())
                        .build())
                .toList();

        return PageResponse.<AccountReportDto>builder()
                .data(data)
                .page(movementsPage.getNumber())
                .size(movementsPage.getSize())
                .total(movementsPage.getTotalElements())
                .build();
    }
}
