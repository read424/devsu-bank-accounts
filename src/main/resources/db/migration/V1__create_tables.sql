CREATE TABLE IF NOT EXISTS clientes_mirror (
    id          BIGINT PRIMARY KEY,
    cliente_id  VARCHAR(50)  NOT NULL UNIQUE,
    nombre      VARCHAR(150) NOT NULL,
    estado      BOOLEAN      NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ           DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS cuentas (
    id            BIGSERIAL        PRIMARY KEY,
    numero_cuenta VARCHAR(20)      NOT NULL UNIQUE,
    tipo_cuenta   VARCHAR(20)      NOT NULL,
    saldo_inicial DOUBLE PRECISION NOT NULL,
    estado        BOOLEAN          NOT NULL,
    cliente_id    BIGINT           NOT NULL REFERENCES clientes_mirror(id),
    created_at    TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ               DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS movimientos (
    id               BIGSERIAL        PRIMARY KEY,
    fecha            TIMESTAMP        NOT NULL,
    tipo_movimiento  VARCHAR(20)      NOT NULL,
    valor            DOUBLE PRECISION NOT NULL,
    saldo            DOUBLE PRECISION NOT NULL,
    cuenta_id        BIGINT           NOT NULL REFERENCES cuentas(id),
    created_at       TIMESTAMPTZ      NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ               DEFAULT NOW()
);
