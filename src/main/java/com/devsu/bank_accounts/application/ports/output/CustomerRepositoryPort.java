package com.devsu.bank_accounts.application.ports.output;

import com.devsu.bank_accounts.domain.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepositoryPort {
    Optional<Customer> findByClienteId(String clienteId);
    Optional<Customer> findById(Long id);
    Customer save(Customer customer);
    List<Customer> findAll();
    boolean existsByIdentificacion(String identificacion);
    void deleteByClienteId(String clienteId);
}
