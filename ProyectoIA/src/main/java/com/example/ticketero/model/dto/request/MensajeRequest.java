package com.example.ticketero.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MensajeRequest(
    @NotBlank(message = "Ticket code is required")
    @Size(min = 8, max = 20, message = "Ticket code must be 8-20 characters")
    String codigoReferencia,

    @NotBlank(message = "Message content is required")
    @Size(min = 1, max = 1000, message = "Message must be 1-1000 characters")
    String contenido,

    @NotBlank(message = "Sender is required")
    @Size(min = 2, max = 50, message = "Sender must be 2-50 characters")
    String enviadoPor
) {}