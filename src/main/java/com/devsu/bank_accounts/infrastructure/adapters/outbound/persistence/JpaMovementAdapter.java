package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence;

import com.devsu.bank_accounts.application.ports.output.MovementRepositoryPort;
import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.AccountEntity;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.MovementEntity;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.mapper.MovementPersistenceMapper;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.repository.JpaAccountRepository;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.repository.JpaMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaMovementAdapter implements MovementRepositoryPort {

    private final JpaMovementRepository jpaMovementRepository;
    private final JpaAccountRepository jpaAccountRepository;
    private final MovementPersistenceMapper movementPersistenceMapper;

    @Override
    public Movement save(Movement movement) {
        MovementEntity entity = movementPersistenceMapper.toEntity(movement);
        AccountEntity account = jpaAccountRepository.findByNumeroCuenta(movement.getNumeroCuenta())
                .orElseThrow(() -> new IllegalStateException("Cuenta no encontrada: " + movement.getNumeroCuenta()));
        entity.setCuenta(account);
        MovementEntity saved = jpaMovementRepository.save(entity);
        return movementPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Movement> findById(Long id) {
        return jpaMovementRepository.findById(id)
                .map(movementPersistenceMapper::toDomain);
    }

    @Override
    public List<Movement> findAll() {
        return jpaMovementRepository.findAll()
                .stream()
                .map(movementPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByCodeOperation(String codeOperation) {
        return jpaMovementRepository.existsByCodeOperation(codeOperation);
    }

    @Override
    public List<Movement> findByNumeroCuentaAndFechaBetween(String numeroCuenta, LocalDateTime start, LocalDateTime end) {
        return jpaMovementRepository.findByCuentaAndFechaBetween(numeroCuenta, start, end)
                .stream()
                .map(movementPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Page<Movement> findReportByClienteId(Long clienteId, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return jpaMovementRepository.findReportByClienteId(clienteId, start, end, pageable)
                .map(movementPersistenceMapper::toDomain);
    }
}
