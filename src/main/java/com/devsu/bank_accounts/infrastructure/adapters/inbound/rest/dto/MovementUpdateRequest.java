package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MovementUpdateRequest {

    @NotNull(message = "El valor es requerido")
    private Double valor;
}
