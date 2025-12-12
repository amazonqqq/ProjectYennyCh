package com.example.ticketero.scheduler;

import com.example.ticketero.model.entity.Ticket;
import com.example.ticketero.model.entity.TicketStatus;
import com.example.ticketero.repository.TicketRepository;
import com.example.ticketero.service.telegram.TelegramService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TicketReminderScheduler {

    private final TicketRepository ticketRepository;
    private final TelegramService telegramService;

    @Scheduled(cron = "0 0 9 * * MON-FRI") // Lunes a Viernes a las 9:00 AM
    public void sendDailyOpenTicketsReminder() {
        log.info("Executing daily open tickets reminder");

        List<Ticket> openTickets = ticketRepository.findByStatus(TicketStatus.ABIERTO);
        
        if (!openTickets.isEmpty()) {
            StringBuilder message = new StringBuilder();
            message.append("📊 *Resumen Diario de Tickets Abiertos*\n\n");
            message.append("Total de tickets abiertos: ").append(openTickets.size()).append("\n\n");
            
            openTickets.stream()
                .limit(10) // Mostrar máximo 10 tickets
                .forEach(ticket -> {
                    message.append("🎫 `").append(ticket.getCodigoReferencia()).append("`\n");
                    message.append("📅 Creado: ").append(ticket.getCreatedAt().toLocalDate()).append("\n");
                    message.append("👤 ID: ").append(ticket.getNationalId()).append("\n\n");
                });
            
            if (openTickets.size() > 10) {
                message.append("... y ").append(openTickets.size() - 10).append(" tickets más.");
            }

            sendReminderMessage(message.toString());
        }
    }

    @Scheduled(cron = "0 0 18 * * FRI") // Viernes a las 6:00 PM
    public void sendWeeklyTicketsSummary() {
        log.info("Executing weekly tickets summary");

        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        
        List<Ticket> recentTickets = ticketRepository.findRecentByStatus(
            TicketStatus.ABIERTO, weekAgo
        );
        
        long totalTickets = ticketRepository.count();
        long openTickets = ticketRepository.findByStatus(TicketStatus.ABIERTO).size();
        long closedTickets = ticketRepository.findByStatus(TicketStatus.CERRADO).size();

        String message = """
            📈 *Resumen Semanal de Tickets*
            
            📊 **Estadísticas Generales:**
            • Total de tickets: %d
            • Tickets abiertos: %d
            • Tickets cerrados: %d
            • Nuevos esta semana: %d
            
            ¡Buen trabajo esta semana! 🎉
            """.formatted(totalTickets, openTickets, closedTickets, recentTickets.size());

        sendReminderMessage(message);
    }

    private void sendReminderMessage(String message) {
        try {
            telegramService.sendCustomMessage(message);
            log.info("Scheduled reminder sent to Telegram");
        } catch (Exception e) {
            log.error("Failed to send scheduled reminder: {}", e.getMessage());
        }
    }
}