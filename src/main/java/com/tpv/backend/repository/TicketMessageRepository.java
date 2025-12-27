package com.tpv.backend.repository;

import com.tpv.backend.entity.TicketMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketMessageRepository extends JpaRepository<TicketMessage, Long> {
    // Obtener todo el chat de un ticket ordenado por fecha
    Page<TicketMessage> findByTicketId(Long ticketId, Pageable pageable);
}