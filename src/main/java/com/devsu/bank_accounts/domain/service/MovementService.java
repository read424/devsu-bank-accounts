package com.devsu.bank_accounts.domain.service;

import com.devsu.bank_accounts.application.ports.input.MovementUseCase;
import com.devsu.bank_accounts.application.ports.output.AccountRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.MovementRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.ReportCachePort;
import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.domain.model.MovementType;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.BusinessException;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.InsufficientBalanceException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovementService implements MovementUseCase {

    private final AccountRepositoryPort  accountRepository;
    private final MovementRepositoryPort movementRepository;
    private final CustomerRepositoryPort customerRepository;
    private final ReportCachePort        reportCache;

    @Override
    @Transactional
    public Movement create(Movement movement) {
        Account account = accountRepository.findByNumeroCuentaWithLock(movement.getNumeroCuenta())
                .orElseThrow(() -> new BusinessException("Cuenta no encontrada"));

        Double saldoAnterior = account.getSaldoInicial();

        // F2: asignar saldo actual antes de ejecutar el movimiento
        movement.setSaldoInicial(saldoAnterior);

        // F3: capturar explícitamente InsufficientBalanceException para que suba al controlador
        try {
            movement.executeMovement(movement.getValor());
        } catch (InsufficientBalanceException e) {
            throw e;
        }

        Double nuevoSaldo = movement.getSaldoInicial(); // executeMovement deja el nuevo saldo aquí

        // F2: actualizar el saldo de la cuenta
        account.setSaldoInicial(nuevoSaldo);
        accountRepository.save(account);

        movement.setFecha(LocalDateTime.now());
        movement.setSaldo(nuevoSaldo);
        movement.setSaldoInicial(saldoAnterior);
        movement.setTipoMovimiento(movement.getValor() < 0 ? MovementType.RETIRO : MovementType.DEPOSITO);
        movement.setTipoCuenta(account.getTipoCuenta());
        movement.setEstado(account.getEstado());

        try {
            Movement saved = movementRepository.save(movement);
            resolveClienteCodeAndEvict(account.getClientId());
            return saved;
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Operación duplicada: " + movement.getCodeOperation());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Movement findById(Long id) {
        return movementRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Movimiento no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Movement> findAll() {
        return movementRepository.findAll();
    }

    @Override
    @Transactional
    public Movement update(Long id, Double newValor) {
        Movement movement = movementRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Movimiento no encontrado"));

        Account account = accountRepository.findByNumeroCuentaWithLock(movement.getNumeroCuenta())
                .orElseThrow(() -> new BusinessException("Cuenta no encontrada"));

        // Revertir el efecto del movimiento original y aplicar el nuevo valor
        Double saldoRevertido = account.getSaldoInicial() - movement.getValor();
        Double nuevoSaldo = saldoRevertido + newValor;

        if (nuevoSaldo < 0) {
            throw new InsufficientBalanceException("Saldo no disponible");
        }

        account.setSaldoInicial(nuevoSaldo);
        accountRepository.save(account);

        movement.setValor(newValor);
        movement.setSaldo(nuevoSaldo);
        movement.setTipoMovimiento(newValor < 0 ? MovementType.RETIRO : MovementType.DEPOSITO);

        Movement updated = movementRepository.save(movement);
        resolveClienteCodeAndEvict(account.getClientId());
        return updated;
    }

    /** Looks up the customer's String clienteCode (clientId) from the numeric Long id and evicts its cache. */
    private void resolveClienteCodeAndEvict(Long numericClientId) {
        customerRepository.findById(numericClientId)
                .ifPresent(c -> reportCache.evictByClienteCode(c.getClientId()));
    }
}
