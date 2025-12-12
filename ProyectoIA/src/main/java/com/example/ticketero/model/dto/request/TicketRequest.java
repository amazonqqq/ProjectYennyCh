package com.example.ticketero.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TicketRequest(
    @NotBlank(message = "National ID is required")
    @Pattern(regexp = "^[0-9]{8,12}$", message = "National ID must be 8-12 digits")
    String nationalId,

    @NotBlank(message = "Initial message is required")
    @Size(min = 10, max = 1000, message = "Message must be 10-1000 characters")
    String mensajeInicial
) {}