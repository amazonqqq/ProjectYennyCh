package com.example.ticketero.service;

import com.example.ticketero.exception.TicketNotFoundException;
import com.example.ticketero.model.dto.request.TicketRequest;
import com.example.ticketero.model.dto.response.MensajeResponse;
import com.example.ticketero.model.dto.response.TicketResponse;
import com.example.ticketero.model.entity.Mensaje;
import com.example.ticketero.model.entity.Ticket;
import com.example.ticketero.model.entity.TicketStatus;
import com.example.ticketero.repository.TicketRepository;
import com.example.ticketero.service.telegram.TelegramService;
import com.example.ticketero.util.CodigoGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CodigoGenerator codigoGenerator;
    private final TelegramService telegramService;

    @Transactional
    public TicketResponse create(TicketRequest request) {
        log.info("Creating ticket for national ID: {}", request.nationalId());

        String codigoReferencia = generateCodigoReferencia();

        Ticket ticket = Ticket.builder()
            .codigoReferencia(codigoReferencia)
            .nationalId(request.nationalId())
            .status(TicketStatus.ABIERTO)
            .build();

        Mensaje mensajeInicial = Mensaje.builder()
            .contenido(request.mensajeInicial())
            .enviadoPor("USUARIO")
            .ticket(ticket)
            .build();

        ticket.getMensajes().add(mensajeInicial);
        Ticket saved = ticketRepository.save(ticket);

        // Enviar notificación a Telegram
        telegramService.sendTicketCreatedNotification(codigoReferencia, request.nationalId());

        log.info("Ticket created with code: {}", codigoReferencia);
        return toResponse(saved);
    }

    public Optional<TicketResponse> findByCodigoReferencia(String codigoReferencia) {
        return ticketRepository.findByCodigoReferenciaWithMensajes(codigoReferencia)
            .map(this::toResponse);
    }

    public List<TicketResponse> findByNationalId(String nationalId) {
        return ticketRepository.findByNationalId(nationalId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public TicketResponse updateStatus(String codigoReferencia, TicketStatus newStatus) {
        Ticket ticket = ticketRepository.findByCodigoReferencia(codigoReferencia)
            .orElseThrow(() -> new TicketNotFoundException(codigoReferencia));

        String oldStatus = ticket.getStatus().name();
        ticket.setStatus(newStatus);
        
        // Enviar notificación a Telegram
        telegramService.sendTicketStatusUpdate(codigoReferencia, oldStatus, newStatus.name());
        
        log.info("Ticket {} status updated to {}", codigoReferencia, newStatus);
        return toResponse(ticket);
    }

    private String generateCodigoReferencia() {
        String codigo;
        do {
            codigo = codigoGenerator.generateTicketCode();
        } while (ticketRepository.existsByCodigoReferencia(codigo));
        return codigo;
    }

    private TicketResponse toResponse(Ticket ticket) {
        List<MensajeResponse> mensajes = ticket.getMensajes()
            .stream()
            .map(this::toMensajeResponse)
            .toList();

        return new TicketResponse(
            ticket.getId(),
            ticket.getCodigoReferencia(),
            ticket.getNationalId(),
            ticket.getStatus().name(),
            ticket.getCreatedAt(),
            ticket.getUpdatedAt(),
            mensajes
        );
    }

    private MensajeResponse toMensajeResponse(Mensaje mensaje) {
        return new MensajeResponse(
            mensaje.getId(),
            mensaje.getContenido(),
            mensaje.getEnviadoPor(),
            mensaje.getCreatedAt()
        );
    }
}