package com.devsu.bank_accounts.infrastructure.adapters.inbound.messaging.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomerEventDto {
    private Long id;
    private String clienteId;
    private String nombre;
    private String identificacion;
    private String direccion;
    private String telefono;
    private Boolean estado;
    private LocalDateTime timestamp;
}
