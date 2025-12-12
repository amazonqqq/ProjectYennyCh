-- V1__create_tickets_table.sql
CREATE TABLE tickets (
    id BIGSERIAL PRIMARY KEY,
    codigo_referencia VARCHAR(20) UNIQUE NOT NULL,
    national_id VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP
);

-- Índices para performance
CREATE INDEX idx_tickets_codigo_referencia ON tickets(codigo_referencia);
CREATE INDEX idx_tickets_national_id ON tickets(national_id);
CREATE INDEX idx_tickets_status ON tickets(status);
CREATE INDEX idx_tickets_created_at ON tickets(created_at DESC);