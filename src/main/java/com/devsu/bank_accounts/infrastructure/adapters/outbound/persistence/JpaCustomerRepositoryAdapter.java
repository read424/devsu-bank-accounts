package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence;

import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.CustomerEntity;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.mapper.CustomerPersistenceMapper;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.repository.JpaCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaCustomerRepositoryAdapter implements CustomerRepositoryPort {

    private final JpaCustomerRepository jpaCustomerRepository;
    private final CustomerPersistenceMapper customerPersistenceMapper;

    @Override
    public Customer save(Customer customer) {
        CustomerEntity entity = customerPersistenceMapper.toEntity(customer);
        CustomerEntity saved = jpaCustomerRepository.save(entity);
        return customerPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return jpaCustomerRepository.findById(id)
                .map(customerPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Customer> findByClienteId(String clienteId) {
        return jpaCustomerRepository.findByClienteId(clienteId)
                .map(customerPersistenceMapper::toDomain);
    }

    @Override
    public List<Customer> findAll() {
        return List.of();
    }

    @Override
    public boolean existsByIdentificacion(String identificacion) {
        return false;
    }

    @Override
    public void deleteByClienteId(String clienteId) {

    }
}
