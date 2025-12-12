-- V2__create_mensajes_table.sql
CREATE TABLE mensajes (
    id BIGSERIAL PRIMARY KEY,
    contenido TEXT NOT NULL,
    enviado_por VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    ticket_id BIGINT NOT NULL,
    CONSTRAINT fk_mensaje_ticket FOREIGN KEY (ticket_id)
        REFERENCES tickets(id) ON DELETE CASCADE
);

-- Índices para performance
CREATE INDEX idx_mensajes_ticket_id ON mensajes(ticket_id);
CREATE INDEX idx_mensajes_enviado_por ON mensajes(enviado_por);
CREATE INDEX idx_mensajes_created_at ON mensajes(created_at DESC);