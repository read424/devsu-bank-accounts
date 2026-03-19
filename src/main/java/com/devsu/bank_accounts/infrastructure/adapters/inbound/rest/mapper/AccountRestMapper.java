package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.mapper;

import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountRequest;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountResponse;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountRestMapper {


    Account toDomain(AccountRequest request);

    Account toDomain(AccountUpdateRequest request);

    @Mapping(target = "tipoCuenta", expression = "java(account.getTipoCuenta().name())")
    AccountResponse toResponse(Account account);

    List<AccountResponse> toResponseList(List<Account> accounts);
}
