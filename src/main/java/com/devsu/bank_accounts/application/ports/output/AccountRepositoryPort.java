package com.devsu.bank_accounts.application.ports.output;

import com.devsu.bank_accounts.domain.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepositoryPort {
    Account save(Account account);
    Optional<Account> findByNumeroCuenta(String numeroCuenta);
    Optional<Account> findByNumeroCuentaWithLock(String numeroCuenta);
    List<Account> findByClienteId(Long clienteId);
    List<Account> findAll();
    boolean existsByNumeroCuenta(String numeroCuenta);
}
