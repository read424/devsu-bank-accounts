package com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.mapper;

import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.infrastructure.adapters.outbound.persistence.entity.MovementEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MovementPersistenceMapper {

    @Mapping(target = "cuenta", ignore = true)
    MovementEntity toEntity(Movement domain);

    @Mapping(target = "numeroCuenta", source = "cuenta.numeroCuenta")
    @Mapping(target = "tipoCuenta", source = "cuenta.tipoCuenta")
    @Mapping(target = "estado", source = "cuenta.estado")
    Movement toDomain(MovementEntity entity);
}
