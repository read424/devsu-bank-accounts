package com.devsu.bank_accounts.application.ports.output;

public interface ReportCachePort {

    /**
     * Evicts all cached report entries for the given clienteCode.
     * Called whenever a movement is created or updated for an account
     * belonging to that client.
     *
     * @param clienteCode the client identifier used as the cache key prefix
     */
    void evictByClienteCode(String clienteCode);
}
