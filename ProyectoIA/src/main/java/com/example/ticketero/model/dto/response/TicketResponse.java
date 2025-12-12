package com.example.ticketero.model.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record TicketResponse(
    Long id,
    String codigoReferencia,
    String nationalId,
    String status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    List<MensajeResponse> mensajes
) {}