package com.devsu.bank_accounts.application.ports.input;

import com.devsu.bank_accounts.domain.model.Account;

import java.util.List;

public interface AccountUseCase {
    Account create(Account account);
    Account findByNumeroCuenta(String numeroCuenta);
    List<Account> findByClienteCode(String clienteCode);
    List<Account> findAll();
    Account update(String numeroCuenta, Account account);
    void delete(String numeroCuenta);
}
