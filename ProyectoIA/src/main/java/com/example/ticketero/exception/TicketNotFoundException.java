package com.example.ticketero.exception;

public class TicketNotFoundException extends RuntimeException {
    
    public TicketNotFoundException(String codigoReferencia) {
        super("Ticket not found with code: " + codigoReferencia);
    }
    
    public TicketNotFoundException(Long id) {
        super("Ticket not found with ID: " + id);
    }
}