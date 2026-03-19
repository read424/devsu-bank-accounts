package com.devsu.bank_accounts.domain.service;

import com.devsu.bank_accounts.application.ports.input.AccountUseCase;
import com.devsu.bank_accounts.application.ports.output.AccountRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class AccountService implements AccountUseCase {

    private static final String BANK_PREFIX = "2254";
    private final AccountRepositoryPort accountRepository;
    private final CustomerRepositoryPort customerRepository;

    @Override
    @Transactional
    public Account create(Account account) {
        Customer customer = customerRepository.findByClienteId(account.getClienteCode())
                .orElseThrow(() -> new BusinessException("Cliente no sincronizado o inexistente."));

        String numberAccount;
        do {
            numberAccount = generateRandomAccountNumber();
        } while (accountRepository.existsByNumeroCuenta(numberAccount));

        account.setNumeroCuenta(numberAccount);
        account.setClientId(customer.getId());

        Account savedAccount = accountRepository.save(account);
        savedAccount.setNombreCliente(customer.getFullName());
        return savedAccount;
    }

    @Override
    @Transactional(readOnly = true)
    public Account findByNumeroCuenta(String numeroCuenta) {
        Account account = accountRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new BusinessException("Numero de cuenta no encontrado."));

        Customer customer = customerRepository.findById(account.getClientId())
                .orElseThrow(() -> new BusinessException("Cliente no sincronizado o inexistente."));
        account.setNombreCliente(customer.getFullName());

        return account;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findByClienteCode(String clienteCode) {
        Customer customer = customerRepository.findByClienteId(clienteCode)
                .orElseThrow(() -> new BusinessException("Cliente no sincronizado o inexistente."));

        List<Account> accounts = accountRepository.findByClienteId(customer.getId());
        accounts.forEach(account -> account.setNombreCliente(customer.getFullName()));
        return accounts;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findAll() {
        List<Account> accounts = accountRepository.findAll();
        Map<Long, String> customerNameCache = new HashMap<>();
        for (Account account : accounts) {
            String nombre = customerNameCache.computeIfAbsent(
                    account.getClientId(),
                    id -> customerRepository.findById(id)
                            .map(Customer::getFullName)
                            .orElse(null)
            );
            account.setNombreCliente(nombre);
        }
        return accounts;
    }

    @Override
    @Transactional
    public Account update(String numeroCuenta, Account account) {
        Account existing = accountRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new BusinessException("Numero de cuenta no encontrado."));

        existing.setTipoCuenta(account.getTipoCuenta());
        existing.setEstado(account.getEstado());

        Account updated = accountRepository.save(existing);

        customerRepository.findById(existing.getClientId())
                .ifPresent(customer -> updated.setNombreCliente(customer.getFullName()));

        return updated;
    }

    @Override
    @Transactional
    public void delete(String numeroCuenta) {
        Account account = accountRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new BusinessException("Numero de cuenta no encontrado."));

        if (Boolean.FALSE.equals(account.getEstado())) {
            throw new BusinessException("La cuenta ya se encuentra inactiva.");
        }

        account.setEstado(false);
        accountRepository.save(account);
    }

    private String generateRandomAccountNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(BANK_PREFIX);
        for (int i = 0; i < 16; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
