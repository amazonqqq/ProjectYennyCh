package com.example.ticketero.repository;

import com.example.ticketero.model.entity.Ticket;
import com.example.ticketero.model.entity.TicketStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TicketRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void findByCodigoReferencia_ShouldReturnTicket() {
        // Given
        Ticket ticket = Ticket.builder()
            .codigoReferencia("TK12345678")
            .nationalId("12345678")
            .status(TicketStatus.ABIERTO)
            .build();
        entityManager.persistAndFlush(ticket);

        // When
        Optional<Ticket> result = ticketRepository.findByCodigoReferencia("TK12345678");

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getCodigoReferencia()).isEqualTo("TK12345678");
    }

    @Test
    void findByNationalId_ShouldReturnAllTicketsForUser() {
        // Given
        String nationalId = "12345678";
        Ticket ticket1 = Ticket.builder()
            .codigoReferencia("TK11111111")
            .nationalId(nationalId)
            .status(TicketStatus.ABIERTO)
            .build();
        Ticket ticket2 = Ticket.builder()
            .codigoReferencia("TK22222222")
            .nationalId(nationalId)
            .status(TicketStatus.CERRADO)
            .build();
        
        entityManager.persist(ticket1);
        entityManager.persist(ticket2);
        entityManager.flush();

        // When
        List<Ticket> results = ticketRepository.findByNationalId(nationalId);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Ticket::getNationalId)
            .containsOnly(nationalId);
    }

    @Test
    void existsByCodigoReferencia_ShouldReturnTrue_WhenExists() {
        // Given
        Ticket ticket = Ticket.builder()
            .codigoReferencia("TK12345678")
            .nationalId("12345678")
            .status(TicketStatus.ABIERTO)
            .build();
        entityManager.persistAndFlush(ticket);

        // When
        boolean exists = ticketRepository.existsByCodigoReferencia("TK12345678");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void findByStatus_ShouldReturnTicketsWithSpecificStatus() {
        // Given
        Ticket openTicket = Ticket.builder()
            .codigoReferencia("TK11111111")
            .nationalId("11111111")
            .status(TicketStatus.ABIERTO)
            .build();
        Ticket closedTicket = Ticket.builder()
            .codigoReferencia("TK22222222")
            .nationalId("22222222")
            .status(TicketStatus.CERRADO)
            .build();
        
        entityManager.persist(openTicket);
        entityManager.persist(closedTicket);
        entityManager.flush();

        // When
        List<Ticket> openTickets = ticketRepository.findByStatus(TicketStatus.ABIERTO);

        // Then
        assertThat(openTickets).hasSize(1);
        assertThat(openTickets.get(0).getStatus()).isEqualTo(TicketStatus.ABIERTO);
    }
}