package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto;

import com.devsu.bank_accounts.domain.model.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class AccountRequest {

    @NotNull(message = "El tipo de cuenta es requerido")
    private AccountType tipoCuenta;

    @NotNull(message = "El saldo inicial es requerido")
    @Positive(message = "El saldo inicial debe ser mayor a cero")
    private Double saldoInicial;

    @NotNull(message = "El estado es requerido")
    private Boolean estado;

    @NotBlank(message = "El codigo de cliente es requerido")
    private String clienteCode;
}
