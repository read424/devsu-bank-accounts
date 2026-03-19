package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.mapper;

import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.AccountEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountPersistenceMapper {

    @Mapping(target = "clientId", source = "clienteId")
    @Mapping(target = "clienteCode", ignore = true)
    @Mapping(target = "nombreCliente", ignore = true)
    Account toDomain(AccountEntity entity);

    @Mapping(target = "clienteId", source = "clientId")
    AccountEntity toEntity(Account domain);
}
