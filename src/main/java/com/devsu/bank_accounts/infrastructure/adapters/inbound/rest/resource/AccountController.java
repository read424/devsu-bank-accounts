package com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.resource;

import com.devsu.bank_accounts.application.ports.input.AccountUseCase;
import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountRequest;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountResponse;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountUpdateRequest;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.mapper.AccountRestMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class AccountController {

    private final AccountUseCase accountUseCase;
    private final AccountRestMapper accountRestMapper;

    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountRequest request) {
        Account accountDomain = accountRestMapper.toDomain(request);

        Account accountSaved = accountUseCase.create(accountDomain);

        return new ResponseEntity<>(
                accountRestMapper.toResponse(accountSaved),
                HttpStatus.CREATED
        );
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> findAll(@RequestParam(required = false) String clienteCode) {

        List<Account> accounts = clienteCode != null
                ? accountUseCase.findByClienteCode(clienteCode)
                : accountUseCase.findAll();

        return ResponseEntity.ok(accountRestMapper.toResponseList(accounts));
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<AccountResponse> findByNumAccount(@PathVariable String numeroCuenta) {

        Account account = accountUseCase.findByNumeroCuenta(numeroCuenta);

        return ResponseEntity.ok(accountRestMapper.toResponse(account));
    }

    @PutMapping("/{numeroCuenta}")
    public ResponseEntity<AccountResponse> update(@PathVariable String numeroCuenta,
                                                  @Valid @RequestBody AccountUpdateRequest request) {
        Account account = accountRestMapper.toDomain(request);
        Account updated = accountUseCase.update(numeroCuenta, account);
        return ResponseEntity.ok(accountRestMapper.toResponse(updated));
    }

    @DeleteMapping("/{numeroCuenta}")
    public ResponseEntity<Void> delete(@PathVariable String numeroCuenta) {
        accountUseCase.delete(numeroCuenta);
        return ResponseEntity.noContent().build();
    }
}