package com.devsu.bank_accounts.domain.service;

import com.devsu.bank_accounts.application.ports.output.AccountRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.MovementRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.ReportCachePort;
import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.domain.model.AccountType;
import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.domain.model.MovementType;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.BusinessException;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.InsufficientBalanceException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovementServiceTest {

    @Mock
    private AccountRepositoryPort  accountRepository;

    @Mock
    private MovementRepositoryPort movementRepository;

    @Mock
    private CustomerRepositoryPort customerRepository;

    @Mock
    private ReportCachePort reportCache;

    @InjectMocks
    private MovementService movementService;

    @Test
    @DisplayName("create: deposito exitoso actualiza saldo de la cuenta")
    void create_whenSufficientBalance_savesMovementAndUpdatesAccount() {
        Account account = Account.builder()
                .numeroCuenta("2254001").saldoInicial(1000.0)
                .tipoCuenta(AccountType.AHORROS).estado(true).clientId(10L).build();
        Movement input = Movement.builder()
                .numeroCuenta("2254001").valor(500.0).codeOperation("uuid-001").build();
        Movement saved = Movement.builder()
                .id(1L).numeroCuenta("2254001").valor(500.0)
                .saldoInicial(1000.0).saldo(1500.0)
                .tipoMovimiento(MovementType.DEPOSITO).build();
        Customer customer = Customer.builder().clientId("CLI001").build();

        when(accountRepository.findByNumeroCuentaWithLock("2254001")).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(movementRepository.save(any())).thenReturn(saved);
        when(customerRepository.findById(10L)).thenReturn(Optional.of(customer));

        Movement result = movementService.create(input);

        assertThat(result.getSaldo()).isEqualTo(1500.0);
        assertThat(result.getTipoMovimiento()).isEqualTo(MovementType.DEPOSITO);
        verify(accountRepository).save(argThat(a -> a.getSaldoInicial().equals(1500.0)));
        verify(reportCache).evictByClienteCode("CLI001");
    }

    @Test
    @DisplayName("create: retiro sin saldo lanza InsufficientBalanceException")
    void create_whenInsufficientBalance_throwsInsufficientBalanceException() {
        Account account = Account.builder()
                .numeroCuenta("2254001").saldoInicial(100.0)
                .tipoCuenta(AccountType.AHORROS).estado(true).build();
        Movement input = Movement.builder()
                .numeroCuenta("2254001").valor(-500.0).codeOperation("uuid-002").build();

        when(accountRepository.findByNumeroCuentaWithLock("2254001")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> movementService.create(input))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("Saldo no disponible");

        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("create: lanza BusinessException si la cuenta no existe")
    void create_whenAccountNotFound_throwsBusinessException() {
        Movement input = Movement.builder().numeroCuenta("NOEXISTE").build();
        when(accountRepository.findByNumeroCuentaWithLock("NOEXISTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movementService.create(input))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Cuenta no encontrada");
    }

    @Test
    @DisplayName("create: lanza BusinessException si el codeOperation es duplicado")
    void create_whenDuplicateCodeOperation_throwsBusinessException() {
        Account account = Account.builder()
                .numeroCuenta("2254001").saldoInicial(1000.0)
                .tipoCuenta(AccountType.AHORROS).estado(true).build();
        Movement input = Movement.builder()
                .numeroCuenta("2254001").valor(100.0).codeOperation("uuid-dup").build();

        when(accountRepository.findByNumeroCuentaWithLock("2254001")).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);
        when(movementRepository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThatThrownBy(() -> movementService.create(input))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Operación duplicada");
    }
}
