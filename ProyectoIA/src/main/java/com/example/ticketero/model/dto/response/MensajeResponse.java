package com.example.ticketero.model.dto.response;

import java.time.LocalDateTime;

public record MensajeResponse(
    Long id,
    String contenido,
    String enviadoPor,
    LocalDateTime createdAt
) {}