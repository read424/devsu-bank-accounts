package com.devsu.bank_accounts.domain.model;

import com.devsu.bank_accounts.infrastructure.adapters.inbound.exceptions.InsufficientBalanceException;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class Movement {
    private Long id;
    private String codeOperation;
    private LocalDateTime fecha;
    private MovementType tipoMovimiento;
    private Double valor;
    private Double saldo;//Saldo despues del movimiento
    private String numeroCuenta;

    private AccountType tipoCuenta;
    private Double saldoInicial; // Saldo antes del movimiento
    private Boolean estado;      // Estado de la cuenta al momento del movimiento

    public void executeMovement(Double amount) {
        Double nuevoSaldo = this.saldoInicial + amount;
        if (nuevoSaldo < 0) {
            throw new InsufficientBalanceException("Saldo no disponible");
        }
        this.saldoInicial = nuevoSaldo;
    }
}
