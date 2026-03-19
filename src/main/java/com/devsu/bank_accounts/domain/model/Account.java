package com.devsu.bank_accounts.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {
    private Long id;
    private String numeroCuenta;
    private AccountType tipoCuenta;
    private Double saldoInicial;
    private Boolean estado;
    private Long clientId;
    private String clienteCode;
    private String nombreCliente;
}
