package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence;

import com.devsu.bank_accounts.application.ports.output.AccountRepositoryPort;
import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.AccountEntity;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.mapper.AccountPersistenceMapper;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.repository.JpaAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaAccountAdapter implements AccountRepositoryPort {

    private final JpaAccountRepository jpaAccountRepository;
    private final AccountPersistenceMapper accountPersistenceMapper;

    @Override
    public Account save(Account account) {
        AccountEntity entity = accountPersistenceMapper.toEntity(account);

        AccountEntity savedEntity = jpaAccountRepository.save(entity);

        return accountPersistenceMapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Account> findByNumeroCuenta(String numeroCuenta) {
        return jpaAccountRepository.findByNumeroCuenta(numeroCuenta)
                .map(accountPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Account> findByNumeroCuentaWithLock(String numeroCuenta) {
        return jpaAccountRepository.findByNumCuentaWithLock(numeroCuenta)
                .map(accountPersistenceMapper::toDomain);
    }

    @Override
    public List<Account> findByClienteId(Long clienteId) {
        return jpaAccountRepository.findByClienteId(clienteId)
                .stream()
                .map(accountPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> findAll() {
        return jpaAccountRepository.findAll()
                .stream()
                .map(accountPersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByNumeroCuenta(String numeroCuenta) {
        return jpaAccountRepository.existsByNumeroCuenta(numeroCuenta);
    }
}
