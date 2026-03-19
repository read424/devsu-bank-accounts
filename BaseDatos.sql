-- =============================================================================
-- Bank Accounts - Script completo de base de datos
-- Microservicio: bank-accounts
-- Base de datos: bank_accounts
-- Generado a partir de las migraciones Flyway V1 + V2
-- =============================================================================

-- Crear base de datos (ejecutar como superusuario si aún no existe)
-- CREATE DATABASE bank_accounts;
-- \c bank_accounts

-- =============================================================================
-- TABLA: clientes_mirror
-- Espejo local de los clientes sincronizados desde customerservice vía Kafka.
-- La clave primaria (id) se asigna manualmente (sin SERIAL) ya que el valor
-- proviene del evento Kafka publicado por customerservice.
-- =============================================================================
CREATE TABLE IF NOT EXISTS clientes_mirror (
    id          BIGINT       PRIMARY KEY,
    cliente_id  VARCHAR(50)  NOT NULL UNIQUE,
    nombre      VARCHAR(150) NOT NULL,
    estado      BOOLEAN      NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ           DEFAULT NOW()
);

-- =============================================================================
-- TABLA: cuentas
-- Cuentas bancarias asociadas a un cliente del espejo.
-- numero_cuenta se genera en la capa de aplicación (e.g. "ACC-XXXXXX").
-- =============================================================================
CREATE TABLE IF NOT EXISTS cuentas (
    id            BIGSERIAL        PRIMARY KEY,
    numero_cuenta VARCHAR(20)      NOT NULL UNIQUE,
    tipo_cuenta   VARCHAR(20)      NOT NULL,           -- AHORROS | CORRIENTE
    saldo_inicial DOUBLE PRECISION NOT NULL,
    estado        BOOLEAN          NOT NULL,
    cliente_id    BIGINT           NOT NULL REFERENCES clientes_mirror(id),
    created_at    TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ               DEFAULT NOW()
);

-- =============================================================================
-- TABLA: movimientos
-- Registros de depósitos y retiros vinculados a una cuenta.
-- code_operation garantiza idempotencia (evita movimientos duplicados).
-- saldo_inicial almacena el saldo de la cuenta antes del movimiento.
-- =============================================================================
CREATE TABLE IF NOT EXISTS movimientos (
    id               BIGSERIAL        PRIMARY KEY,
    fecha            TIMESTAMP        NOT NULL,
    tipo_movimiento  VARCHAR(20)      NOT NULL,        -- DEPOSITO | RETIRO
    valor            DOUBLE PRECISION NOT NULL,
    saldo            DOUBLE PRECISION NOT NULL,
    saldo_inicial    DOUBLE PRECISION,
    code_operation   VARCHAR(36)      UNIQUE,
    cuenta_id        BIGINT           NOT NULL REFERENCES cuentas(id),
    created_at       TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ               DEFAULT NOW()
);

-- =============================================================================
-- ÍNDICES
-- =============================================================================
CREATE INDEX IF NOT EXISTS idx_cuentas_cliente_id      ON cuentas     (cliente_id);
CREATE INDEX IF NOT EXISTS idx_movimientos_cuenta_id   ON movimientos (cuenta_id);
CREATE INDEX IF NOT EXISTS idx_movimientos_fecha        ON movimientos (fecha DESC);
CREATE INDEX IF NOT EXISTS idx_movimientos_code_op     ON movimientos (code_operation);
