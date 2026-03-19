package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.repository;

import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaCustomerRepository extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByClienteId(String clienteId);

    Optional<CustomerEntity> findById(Long clienteId);
}
