package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AccountResponse {
    private String numeroCuenta;
    private String tipoCuenta;
    private Double saldoInicial;
    private Boolean estado;
    private String nombreCliente;
}
