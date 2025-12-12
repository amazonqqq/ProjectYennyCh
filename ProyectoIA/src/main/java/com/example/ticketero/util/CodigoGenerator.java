package com.example.ticketero.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class CodigoGenerator {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CODE_LENGTH = 8;

    public String generateTicketCode() {
        StringBuilder code = new StringBuilder("TK");
        
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        
        return code.toString();
    }
}