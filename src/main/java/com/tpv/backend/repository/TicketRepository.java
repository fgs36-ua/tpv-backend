package com.tpv.backend.repository;

import com.tpv.backend.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // Ver tickets de un comercio
    Page<Ticket> findByMerchantId(Integer merchantId, Pageable pageable);

    // Ver tickets asignados a un técnico
    Page<Ticket> findByTechnicianId(Integer technicianId, Pageable pageable);
}