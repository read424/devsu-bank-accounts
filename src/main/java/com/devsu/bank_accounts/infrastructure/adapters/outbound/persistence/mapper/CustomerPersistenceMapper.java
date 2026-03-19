package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.mapper;

import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.CustomerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CustomerPersistenceMapper {

    @Mapping(source = "fullName", target = "nombre")
    @Mapping(source = "clientId", target = "clienteId")
    CustomerEntity toEntity(Customer customer);

    @Mapping(source = "nombre", target = "fullName")
    @Mapping(source = "clienteId", target = "clientId")
    Customer toDomain(CustomerEntity entity);

    List<Customer> toDomainList(List<CustomerEntity> entities);
}
