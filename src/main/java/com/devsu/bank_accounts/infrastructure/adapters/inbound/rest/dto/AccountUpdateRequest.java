package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto;

import com.devsu.bank_accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AccountUpdateRequest {

    @NotNull(message = "El tipo de cuenta es requerido")
    private AccountType tipoCuenta;

    @NotNull(message = "El estado es requerido")
    private Boolean estado;
}
