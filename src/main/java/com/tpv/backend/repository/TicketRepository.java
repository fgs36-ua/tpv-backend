package com.tpv.backend.repository;

import com.tpv.backend.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // Ver tickets de un comercio
    List<Ticket> findByMerchantId(Integer merchantId);

    // Ver tickets asignados a un técnico
    List<Ticket> findByTechnicianId(Integer technicianId);
}