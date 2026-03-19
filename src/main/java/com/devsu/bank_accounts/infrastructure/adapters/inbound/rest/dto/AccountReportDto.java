package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountReportDto {
    private String fecha;
    private String cliente;

    @JsonProperty("nro_cuenta")
    private String nroCuenta;

    private String tipo;

    @JsonProperty("saldo_incial")
    private Double saldoInicial;

    private Boolean estado;
    private Double movimiento;

    @JsonProperty("saldo_disponible")
    private Double saldoDisponible;

    @JsonProperty("cod_operacion")
    private String codOperacion;
}
