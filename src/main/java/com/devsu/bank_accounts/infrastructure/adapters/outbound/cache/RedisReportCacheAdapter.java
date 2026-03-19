package com.devsu.bank_accounts.infrastructure.adapters.outbound.cache;

import com.devsu.bank_accounts.application.ports.output.ReportCachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisReportCacheAdapter implements ReportCachePort {

    private static final String CACHE_KEY_PREFIX = "account-report::";

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void evictByClienteCode(String clienteCode) {
        String pattern = CACHE_KEY_PREFIX + clienteCode + "*";
        Set<String> keys = redisTemplate.keys(pattern);

        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            log.debug("Evicted {} report cache entries for clienteCode={}", keys.size(), clienteCode);
        }
    }
}
