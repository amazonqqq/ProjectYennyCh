package com.example.ticketero.controller;

import com.example.ticketero.model.dto.request.TicketRequest;
import com.example.ticketero.model.dto.response.TicketResponse;
import com.example.ticketero.service.TicketService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TicketController.class)
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TicketService ticketService;

    @Test
    void create_WithValidRequest_ShouldReturn201() throws Exception {
        // Given
        TicketRequest request = new TicketRequest("12345678", "Este es un mensaje inicial válido");
        TicketResponse response = new TicketResponse(
            1L, "TK12345678", "12345678", "ABIERTO", 
            LocalDateTime.now(), null, List.of()
        );
        
        when(ticketService.create(any(TicketRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigoReferencia").value("TK12345678"))
                .andExpect(jsonPath("$.nationalId").value("12345678"))
                .andExpect(jsonPath("$.status").value("ABIERTO"));
    }

    @Test
    void create_WithInvalidNationalId_ShouldReturn400() throws Exception {
        // Given
        TicketRequest request = new TicketRequest("123", "Este es un mensaje inicial válido");

        // When & Then
        mockMvc.perform(post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void getByCodigoReferencia_WhenExists_ShouldReturn200() throws Exception {
        // Given
        String codigo = "TK12345678";
        TicketResponse response = new TicketResponse(
            1L, codigo, "12345678", "ABIERTO", 
            LocalDateTime.now(), null, List.of()
        );
        
        when(ticketService.findByCodigoReferencia(codigo)).thenReturn(Optional.of(response));

        // When & Then
        mockMvc.perform(get("/api/tickets/{codigo}", codigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoReferencia").value(codigo));
    }

    @Test
    void getByCodigoReferencia_WhenNotExists_ShouldReturn404() throws Exception {
        // Given
        String codigo = "TK99999999";
        when(ticketService.findByCodigoReferencia(codigo)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/tickets/{codigo}", codigo))
                .andExpect(status().isNotFound());
    }
}