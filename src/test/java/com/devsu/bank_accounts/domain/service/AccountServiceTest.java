package com.devsu.bank_accounts.domain.service;

import com.devsu.bank_accounts.application.ports.output.AccountRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.domain.model.AccountType;
import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepositoryPort accountRepository;

    @Mock
    private CustomerRepositoryPort customerRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    @DisplayName("create: cuenta creada con nombre de cliente cuando el cliente existe")
    void create_whenCustomerExists_savesAccountAndReturnsWithClientName() {
        Customer customer = Customer.builder()
                .id(1L).clientId("CLI001").fullName("Juan Perez").estado(true).build();
        Account input = Account.builder()
                .clienteCode("CLI001").tipoCuenta(AccountType.AHORROS)
                .saldoInicial(500.0).estado(true).build();
        Account saved = Account.builder()
                .id(1L).numeroCuenta("22541234567890123456").clientId(1L)
                .tipoCuenta(AccountType.AHORROS).saldoInicial(500.0).estado(true).build();

        when(customerRepository.findByClienteId("CLI001")).thenReturn(Optional.of(customer));
        when(accountRepository.existsByNumeroCuenta(anyString())).thenReturn(false);
        when(accountRepository.save(any())).thenReturn(saved);

        Account result = accountService.create(input);

        assertThat(result.getNombreCliente()).isEqualTo("Juan Perez");
        assertThat(result.getClientId()).isEqualTo(1L);
        verify(accountRepository).save(any());
    }

    @Test
    @DisplayName("create: lanza BusinessException cuando el cliente no existe")
    void create_whenCustomerNotFound_throwsBusinessException() {
        Account input = Account.builder().clienteCode("NOEXISTE").build();
        when(customerRepository.findByClienteId("NOEXISTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.create(input))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Cliente no sincronizado");
    }

    @Test
    @DisplayName("findByNumeroCuenta: retorna cuenta enriquecida con nombre de cliente")
    void findByNumeroCuenta_whenFound_returnsAccountWithCustomerName() {
        Account account = Account.builder()
                .id(1L).numeroCuenta("2254001").clientId(1L).build();
        Customer customer = Customer.builder()
                .id(1L).fullName("Maria Lopez").build();

        when(accountRepository.findByNumeroCuenta("2254001")).thenReturn(Optional.of(account));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        Account result = accountService.findByNumeroCuenta("2254001");

        assertThat(result.getNombreCliente()).isEqualTo("Maria Lopez");
    }

    @Test
    @DisplayName("findByNumeroCuenta: lanza BusinessException si la cuenta no existe")
    void findByNumeroCuenta_whenNotFound_throwsBusinessException() {
        when(accountRepository.findByNumeroCuenta("NOEXISTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.findByNumeroCuenta("NOEXISTE"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Numero de cuenta no encontrado");
    }

    @Test
    @DisplayName("delete: desactiva la cuenta cuando está activa")
    void delete_whenActive_setsEstadoFalse() {
        Account account = Account.builder()
                .numeroCuenta("2254001").estado(true).build();
        when(accountRepository.findByNumeroCuenta("2254001")).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenReturn(account);

        accountService.delete("2254001");

        assertThat(account.getEstado()).isFalse();
        verify(accountRepository).save(account);
    }

    @Test
    @DisplayName("delete: lanza BusinessException si la cuenta ya está inactiva")
    void delete_whenAlreadyInactive_throwsBusinessException() {
        Account account = Account.builder()
                .numeroCuenta("2254001").estado(false).build();
        when(accountRepository.findByNumeroCuenta("2254001")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> accountService.delete("2254001"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("ya se encuentra inactiva");
    }
}
