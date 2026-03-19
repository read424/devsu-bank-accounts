ALTER TABLE movimientos
    ADD COLUMN code_operation VARCHAR(36) UNIQUE,
    ADD COLUMN saldo_inicial  DOUBLE PRECISION;
