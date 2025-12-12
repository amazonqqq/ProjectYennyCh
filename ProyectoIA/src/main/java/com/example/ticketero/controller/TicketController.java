package com.example.ticketero.controller;

import com.example.ticketero.model.dto.request.TicketRequest;
import com.example.ticketero.model.dto.response.TicketResponse;
import com.example.ticketero.model.entity.TicketStatus;
import com.example.ticketero.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Slf4j
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<TicketResponse> create(
        @Valid @RequestBody TicketRequest request
    ) {
        log.info("POST /api/tickets - national_id: {}", request.nationalId());
        TicketResponse response = ticketService.create(request);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/{codigoReferencia}")
    public ResponseEntity<TicketResponse> getByCodigoReferencia(
        @PathVariable String codigoReferencia
    ) {
        return ticketService.findByCodigoReferencia(codigoReferencia)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<TicketResponse>> getByNationalId(
        @RequestParam String nationalId
    ) {
        List<TicketResponse> tickets = ticketService.findByNationalId(nationalId);
        return ResponseEntity.ok(tickets);
    }

    @PutMapping("/{codigoReferencia}/status")
    public ResponseEntity<TicketResponse> updateStatus(
        @PathVariable String codigoReferencia,
        @RequestParam TicketStatus status
    ) {
        TicketResponse response = ticketService.updateStatus(codigoReferencia, status);
        return ResponseEntity.ok(response);
    }
}