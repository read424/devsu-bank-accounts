package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.repository;

import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaAccountRepository extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByNumeroCuenta(String numeroCuenta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.numeroCuenta = :numeroCuenta")
    Optional<AccountEntity> findByNumCuentaWithLock(@Param("numeroCuenta") String numeroCuenta);

    List<AccountEntity> findByClienteId(Long clienteId);

    boolean existsByNumeroCuenta(String numeroCuenta);
}
