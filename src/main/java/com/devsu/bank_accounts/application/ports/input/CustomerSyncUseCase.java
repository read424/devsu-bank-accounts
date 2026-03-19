package com.devsu.bank_accounts.application.ports.input;

import com.devsu.bank_accounts.domain.model.Customer;

public interface CustomerSyncUseCase {
    void sync(Customer customer);
}
