package com.devsu.bank_accounts.infrastructure.adapters.inbound.messaging.mapper;

import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.messaging.dto.CustomerEventDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CustomerEventMapper {

    @Mapping(source = "clienteId", target = "clientId")
    @Mapping(source = "nombre", target = "fullName")
    Customer toDomain(CustomerEventDto event);
}
