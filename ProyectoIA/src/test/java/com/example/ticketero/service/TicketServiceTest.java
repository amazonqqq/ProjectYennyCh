package com.example.ticketero.service;

import com.example.ticketero.exception.TicketNotFoundException;
import com.example.ticketero.model.dto.request.TicketRequest;
import com.example.ticketero.model.dto.response.TicketResponse;
import com.example.ticketero.model.entity.Ticket;
import com.example.ticketero.model.entity.TicketStatus;
import com.example.ticketero.repository.TicketRepository;
import com.example.ticketero.service.telegram.TelegramService;
import com.example.ticketero.util.CodigoGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private CodigoGenerator codigoGenerator;

    @Mock
    private TelegramService telegramService;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void create_ShouldCreateTicketSuccessfully() {
        // Given
        TicketRequest request = new TicketRequest("12345678", "Este es un mensaje inicial de prueba");
        String codigoGenerado = "TK12345678";
        
        when(codigoGenerator.generateTicketCode()).thenReturn(codigoGenerado);
        when(ticketRepository.existsByCodigoReferencia(codigoGenerado)).thenReturn(false);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket ticket = invocation.getArgument(0);
            ticket.setId(1L);
            return ticket;
        });

        // When
        TicketResponse response = ticketService.create(request);

        // Then
        assertThat(response.codigoReferencia()).isEqualTo(codigoGenerado);
        assertThat(response.nationalId()).isEqualTo("12345678");
        assertThat(response.status()).isEqualTo("ABIERTO");
        assertThat(response.mensajes()).hasSize(1);
        
        verify(telegramService).sendTicketCreatedNotification(codigoGenerado, "12345678");
        verify(ticketRepository).save(any(Ticket.class));
    }

    @Test
    void findByCodigoReferencia_WhenExists_ShouldReturnTicket() {
        // Given
        String codigo = "TK12345678";
        Ticket ticket = Ticket.builder()
            .id(1L)
            .codigoReferencia(codigo)
            .nationalId("12345678")
            .status(TicketStatus.ABIERTO)
            .build();
        
        when(ticketRepository.findByCodigoReferenciaWithMensajes(codigo))
            .thenReturn(Optional.of(ticket));

        // When
        Optional<TicketResponse> result = ticketService.findByCodigoReferencia(codigo);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().codigoReferencia()).isEqualTo(codigo);
    }

    @Test
    void updateStatus_WhenTicketNotExists_ShouldThrowException() {
        // Given
        String codigo = "TK99999999";
        when(ticketRepository.findByCodigoReferencia(codigo)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> ticketService.updateStatus(codigo, TicketStatus.CERRADO))
            .isInstanceOf(TicketNotFoundException.class)
            .hasMessageContaining(codigo);
    }
}