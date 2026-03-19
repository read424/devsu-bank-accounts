package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.mapper;

import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.MovementRequest;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.MovementResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MovementRestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fecha", ignore = true)
    @Mapping(target = "tipoMovimiento", ignore = true)
    @Mapping(target = "saldo", ignore = true)
    Movement toDomain(MovementRequest request);

    @Mapping(target = "saldoDisponible", source = "saldo")
    @Mapping(target = "fecha", expression = "java(movement.getFecha().toString())")
    @Mapping(target = "tipoCuenta", ignore = true)
    @Mapping(target = "saldoInicial", ignore = true)
    MovementResponse toResponse(Movement movement);
}

