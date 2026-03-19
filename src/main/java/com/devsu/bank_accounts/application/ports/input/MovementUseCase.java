package com.devsu.bank_accounts.application.ports.input;

import com.devsu.bank_accounts.domain.model.Movement;

import java.util.List;

public interface MovementUseCase {
    Movement create(Movement movement);
    Movement findById(Long id);
    List<Movement> findAll();
    Movement update(Long id, Double newValor);
}
