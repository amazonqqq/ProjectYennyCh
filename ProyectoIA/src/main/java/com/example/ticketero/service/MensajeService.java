package com.example.ticketero.service;

import com.example.ticketero.exception.TicketNotFoundException;
import com.example.ticketero.model.dto.request.MensajeRequest;
import com.example.ticketero.model.dto.response.MensajeResponse;
import com.example.ticketero.model.entity.Mensaje;
import com.example.ticketero.model.entity.Ticket;
import com.example.ticketero.repository.MensajeRepository;
import com.example.ticketero.repository.TicketRepository;
import com.example.ticketero.service.telegram.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final TicketRepository ticketRepository;
    private final TelegramService telegramService;

    @Transactional
    public MensajeResponse addMensaje(MensajeRequest request) {
        log.info("Adding message to ticket: {}", request.codigoReferencia());

        Ticket ticket = ticketRepository.findByCodigoReferencia(request.codigoReferencia())
            .orElseThrow(() -> new TicketNotFoundException(request.codigoReferencia()));

        Mensaje mensaje = Mensaje.builder()
            .contenido(request.contenido())
            .enviadoPor(request.enviadoPor())
            .ticket(ticket)
            .build();

        Mensaje saved = mensajeRepository.save(mensaje);
        
        // Enviar notificación a Telegram
        telegramService.sendNewMessageNotification(request.codigoReferencia(), request.enviadoPor());
        
        log.info("Message added to ticket: {}", request.codigoReferencia());
        return toResponse(saved);
    }

    public List<MensajeResponse> findByTicketId(Long ticketId) {
        return mensajeRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private MensajeResponse toResponse(Mensaje mensaje) {
        return new MensajeResponse(
            mensaje.getId(),
            mensaje.getContenido(),
            mensaje.getEnviadoPor(),
            mensaje.getCreatedAt()
        );
    }
}