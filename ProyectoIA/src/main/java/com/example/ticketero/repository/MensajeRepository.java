package com.example.ticketero.repository;

import com.example.ticketero.model.entity.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {

    List<Mensaje> findByTicketIdOrderByCreatedAtAsc(Long ticketId);

    List<Mensaje> findByEnviadoPor(String enviadoPor);

    @Query("""
        SELECT m FROM Mensaje m
        WHERE m.ticket.id = :ticketId
        AND m.createdAt > :fecha
        ORDER BY m.createdAt DESC
        """)
    List<Mensaje> findRecentByTicket(
        @Param("ticketId") Long ticketId,
        @Param("fecha") LocalDateTime fecha
    );

    long countByTicketId(Long ticketId);
}