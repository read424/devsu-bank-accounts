package com.devsu.bank_accounts.domain.service;

import com.devsu.bank_accounts.application.ports.input.CustomerSyncUseCase;
import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.domain.model.Customer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerSyncService implements CustomerSyncUseCase {

    private final CustomerRepositoryPort customerRepository;

    @Override
    @Transactional
    public void sync(Customer customer) {
        customerRepository.save(customer);
    }
}
