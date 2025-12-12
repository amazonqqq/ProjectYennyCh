package com.example.ticketero.service.telegram;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TelegramService {

    private final RestTemplate restTemplate;

    @Value("${telegram.bot.token}")
    private String botToken;

    @Value("${telegram.chat.id}")
    private String chatId;

    public void sendTicketCreatedNotification(String codigoReferencia, String nationalId) {
        String message = """
            🎫 *Nuevo Ticket Creado*
            
            📋 Código: `%s`
            👤 National ID: `%s`
            📅 Fecha: %s
            
            El ticket ha sido registrado exitosamente.
            """.formatted(codigoReferencia, nationalId, java.time.LocalDateTime.now());

        sendMessage(message);
    }

    public void sendTicketStatusUpdate(String codigoReferencia, String oldStatus, String newStatus) {
        String message = """
            🔄 *Estado de Ticket Actualizado*
            
            📋 Código: `%s`
            📊 Estado anterior: %s
            ✅ Nuevo estado: *%s*
            📅 Actualizado: %s
            """.formatted(codigoReferencia, oldStatus, newStatus, java.time.LocalDateTime.now());

        sendMessage(message);
    }

    public void sendNewMessageNotification(String codigoReferencia, String enviadoPor) {
        String message = """
            💬 *Nuevo Mensaje en Ticket*
            
            📋 Código: `%s`
            👤 Enviado por: %s
            📅 Fecha: %s
            
            Revisa el ticket para ver el mensaje completo.
            """.formatted(codigoReferencia, enviadoPor, java.time.LocalDateTime.now());

        sendMessage(message);
    }

    public void sendCustomMessage(String text) {
        sendMessage(text);
    }

    private void sendMessage(String text) {
        try {
            String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = Map.of(
                "chat_id", chatId,
                "text", text,
                "parse_mode", "Markdown"
            );

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            restTemplate.postForObject(url, request, String.class);

            log.info("Telegram notification sent successfully");
        } catch (Exception e) {
            log.error("Failed to send Telegram notification: {}", e.getMessage());
        }
    }
}