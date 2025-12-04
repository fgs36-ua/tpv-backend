package com.tpv.backend.repository;

import com.tpv.backend.entity.TicketMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketMessageRepository extends JpaRepository<TicketMessage, Long> {
    // Obtener todo el chat de un ticket ordenado por fecha
    List<TicketMessage> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}