package com.devsu.bank_accounts.application.ports.output;

import com.devsu.bank_accounts.domain.model.Movement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovementRepositoryPort {
    Movement save(Movement movement);
    Optional<Movement> findById(Long id);
    List<Movement> findAll();
    boolean existsByCodeOperation(String codeOperation);
    List<Movement> findByNumeroCuentaAndFechaBetween(String numeroCuenta, LocalDateTime start, LocalDateTime end);
    Page<Movement> findReportByClienteId(Long clienteId, LocalDateTime start, LocalDateTime end, Pageable pageable);
}
