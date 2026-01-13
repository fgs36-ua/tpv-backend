package com.tpv.backend.repository;

import com.tpv.backend.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // Ver tickets de un comercio
    Page<Ticket> findByMerchantId(Integer merchantId, Pageable pageable);

    // Ver tickets asignados a un técnico
    Page<Ticket> findByTechnicianId(Integer technicianId, Pageable pageable);

    // Cuenta tickets creados por día
    @Query("SELECT CAST(t.createdAt AS LocalDate) as fecha, COUNT(t) as total " +
           "FROM Ticket t " +
           "WHERE t.createdAt >= :startDate " +
           "GROUP BY CAST(t.createdAt AS LocalDate) " +
           "ORDER BY fecha ASC")
    List<Object[]> countDailyTickets(@Param("startDate") LocalDateTime startDate);

    // Cuenta tickets cerrados/resueltos por día
    @Query("SELECT CAST(t.updatedAt AS LocalDate) as fecha, COUNT(t) as total " +
           "FROM Ticket t " +
           "WHERE t.status IN :statuses " +
           "AND t.updatedAt >= :startDate " +
           "GROUP BY CAST(t.updatedAt AS LocalDate) " +
           "ORDER BY fecha ASC")
    List<Object[]> countDailyClosedTickets(
            @Param("statuses") List<Ticket.TicketStatus> statuses,
            @Param("startDate") LocalDateTime startDate);
}