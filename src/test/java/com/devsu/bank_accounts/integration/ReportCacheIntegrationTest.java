package com.devsu.bank_accounts.integration;

import com.devsu.bank_accounts.application.ports.input.MovementUseCase;
import com.devsu.bank_accounts.application.ports.input.ReportUseCase;
import com.devsu.bank_accounts.application.ports.output.AccountRepositoryPort;
import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.devsu.bank_accounts.domain.model.Account;
import com.devsu.bank_accounts.domain.model.AccountType;
import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.domain.model.Movement;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.AccountReportDto;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.rest.dto.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ReportCacheIntegrationTest extends AbstractIntegrationTest {

    private static final Long   CLIENT_NUMERIC_ID = 9001L;
    private static final String CLIENT_CODE       = "CACHE-CLI-001";
    private static final String NUMERO_CUENTA     = "CACHE-ACC-001";
    private static final String CACHE_NAME        = "account-report";

    @Autowired private ReportUseCase          reportUseCase;
    @Autowired private MovementUseCase        movementUseCase;
    @Autowired private CustomerRepositoryPort customerRepository;
    @Autowired private AccountRepositoryPort  accountRepository;
    @Autowired private RedisTemplate<String, Object> redisTemplate;

    @BeforeEach
    void setUp() {
        // Clear all report cache entries before each test
        Set<String> cacheKeys = redisTemplate.keys(CACHE_NAME + "*");
        if (cacheKeys != null && !cacheKeys.isEmpty()) {
            redisTemplate.delete(cacheKeys);
        }

        // Insert customer mirror — id must be assigned manually (mirrors the customerservice id)
        if (customerRepository.findByClienteId(CLIENT_CODE).isEmpty()) {
            customerRepository.save(Customer.builder()
                    .id(CLIENT_NUMERIC_ID)
                    .clientId(CLIENT_CODE)
                    .fullName("Cache Test User")
                    .estado(true)
                    .build());
        }

        // Insert account using the customer's numeric Long id (idempotent)
        if (accountRepository.findByNumeroCuenta(NUMERO_CUENTA).isEmpty()) {
            accountRepository.save(Account.builder()
                    .numeroCuenta(NUMERO_CUENTA)
                    .tipoCuenta(AccountType.AHORROS)
                    .saldoInicial(5000.0)
                    .estado(true)
                    .clientId(CLIENT_NUMERIC_ID)
                    .build());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Primera llamada al reporte almacena el resultado en Redis")
    void whenReportCalledFirstTime_thenResultIsCachedInRedis() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "fecha"));

        reportUseCase.getAccountStatement(CLIENT_CODE, null, null, pageable);

        // Key format matches @Cacheable key expression
        String expectedKey = CACHE_NAME + "::" + CLIENT_CODE + ":null:null:0:20";
        assertThat(redisTemplate.hasKey(expectedKey)).isTrue();
    }

    @Test
    @DisplayName("Segunda llamada devuelve el mismo resultado desde Redis sin tocar la BD")
    void whenReportCalledTwice_secondCallServesFromCache() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "fecha"));

        PageResponse<AccountReportDto> first  = reportUseCase.getAccountStatement(CLIENT_CODE, null, null, pageable);
        PageResponse<AccountReportDto> second = reportUseCase.getAccountStatement(CLIENT_CODE, null, null, pageable);

        assertThat(second.getTotal()).isEqualTo(first.getTotal());
        assertThat(second.getData()).hasSameSizeAs(first.getData());

        String expectedKey = CACHE_NAME + "::" + CLIENT_CODE + ":null:null:0:20";
        assertThat(redisTemplate.hasKey(expectedKey)).isTrue();
    }

    @Test
    @DisplayName("Crear un movimiento invalida todas las entradas de cache del cliente")
    void whenMovementCreated_thenReportCacheIsEvicted() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "fecha"));

        // Populate cache
        reportUseCase.getAccountStatement(CLIENT_CODE, null, null, pageable);
        String cacheKey = CACHE_NAME + "::" + CLIENT_CODE + ":null:null:0:20";
        assertThat(redisTemplate.hasKey(cacheKey)).isTrue();

        // Create movement → triggers eviction
        movementUseCase.create(Movement.builder()
                .numeroCuenta(NUMERO_CUENTA)
                .valor(200.0)
                .codeOperation(UUID.randomUUID().toString())
                .build());

        // All keys for this client must be gone
        Set<String> remaining = redisTemplate.keys(CACHE_NAME + "::" + CLIENT_CODE + "*");
        assertThat(remaining).isNullOrEmpty();
    }

    @Test
    @DisplayName("Tras la eviccion, la siguiente consulta vuelve a poblar el cache")
    void afterEviction_nextReportCallRepopulatesCache() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "fecha"));

        // Initial call → cache populated
        reportUseCase.getAccountStatement(CLIENT_CODE, null, null, pageable);

        // Evict via movement creation
        movementUseCase.create(Movement.builder()
                .numeroCuenta(NUMERO_CUENTA)
                .valor(100.0)
                .codeOperation(UUID.randomUUID().toString())
                .build());

        // Call again → cache repopulated
        reportUseCase.getAccountStatement(CLIENT_CODE, null, null, pageable);

        String expectedKey = CACHE_NAME + "::" + CLIENT_CODE + ":null:null:0:20";
        assertThat(redisTemplate.hasKey(expectedKey)).isTrue();
    }
}
