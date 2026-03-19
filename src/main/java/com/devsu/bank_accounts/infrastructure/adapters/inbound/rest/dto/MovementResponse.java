package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MovementResponse {
    private Long id;
    private String numeroCuenta;
    private String tipoCuenta;
    private Double saldoInicial;
    private Double valor;
    private Double saldo;
    private Double saldoDisponible;
    private String fecha;
}
