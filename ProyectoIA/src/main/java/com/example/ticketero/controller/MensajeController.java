package com.example.ticketero.controller;

import com.example.ticketero.model.dto.request.MensajeRequest;
import com.example.ticketero.model.dto.response.MensajeResponse;
import com.example.ticketero.service.MensajeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mensajes")
@RequiredArgsConstructor
@Slf4j
public class MensajeController {

    private final MensajeService mensajeService;

    @PostMapping
    public ResponseEntity<MensajeResponse> addMensaje(
        @Valid @RequestBody MensajeRequest request
    ) {
        log.info("POST /api/mensajes - ticket: {}", request.codigoReferencia());
        MensajeResponse response = mensajeService.addMensaje(request);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/ticket/{ticketId}")
    public ResponseEntity<List<MensajeResponse>> getByTicketId(
        @PathVariable Long ticketId
    ) {
        List<MensajeResponse> mensajes = mensajeService.findByTicketId(ticketId);
        return ResponseEntity.ok(mensajes);
    }
}