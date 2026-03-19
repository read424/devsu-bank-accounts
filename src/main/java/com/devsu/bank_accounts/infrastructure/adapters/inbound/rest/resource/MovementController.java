package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.resource;

import com.devsu.bank_accounts.application.ports.input.MovementUseCase;
import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.MovementRequest;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.MovementResponse;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.MovementUpdateRequest;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.mapper.MovementRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovementController {

    private final MovementUseCase movementUseCase;
    private final MovementRestMapper movementRestMapper;

    @PostMapping
    public ResponseEntity<MovementResponse> create(@Valid @RequestBody MovementRequest request) {
        Movement movement = movementRestMapper.toDomain(request);
        Movement saved = movementUseCase.create(movement);
        return new ResponseEntity<>(movementRestMapper.toResponse(saved), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MovementResponse>> findAll() {
        List<Movement> movements = movementUseCase.findAll();
        return ResponseEntity.ok(movements.stream().map(movementRestMapper::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovementResponse> findById(@PathVariable Long id) {
        Movement movement = movementUseCase.findById(id);
        return ResponseEntity.ok(movementRestMapper.toResponse(movement));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovementResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody MovementUpdateRequest request) {
        Movement updated = movementUseCase.update(id, request.getValor());
        return ResponseEntity.ok(movementRestMapper.toResponse(updated));
    }
}
