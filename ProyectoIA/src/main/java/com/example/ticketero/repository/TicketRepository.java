package com.example.ticketero.repository;

import com.example.ticketero.model.entity.Ticket;
import com.example.ticketero.model.entity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByCodigoReferencia(String codigoReferencia);

    List<Ticket> findByNationalId(String nationalId);

    List<Ticket> findByStatus(TicketStatus status);

    boolean existsByCodigoReferencia(String codigoReferencia);

    @Query("""
        SELECT t FROM Ticket t
        LEFT JOIN FETCH t.mensajes
        WHERE t.codigoReferencia = :codigo
        """)
    Optional<Ticket> findByCodigoReferenciaWithMensajes(@Param("codigo") String codigoReferencia);

    @Query("""
        SELECT t FROM Ticket t
        WHERE t.status = :status
        AND t.createdAt > :fecha
        ORDER BY t.createdAt DESC
        """)
    List<Ticket> findRecentByStatus(
        @Param("status") TicketStatus status,
        @Param("fecha") LocalDateTime fecha
    );
}