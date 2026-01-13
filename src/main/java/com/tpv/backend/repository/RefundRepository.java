package com.tpv.backend.repository;

import com.tpv.backend.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    // Ver devoluciones de una transacción específica
    List<Refund> findByTransactionId(Long transactionId);

    // Obtiene reembolsos agrupados por día para un comercio
    @Query("SELECT CAST(r.createdAt AS LocalDate) as fecha, SUM(r.amount) as total " +
           "FROM Refund r " +
           "WHERE r.transaction.merchant.id = :merchantId " +
           "AND r.createdAt >= :startDate " +
           "GROUP BY CAST(r.createdAt AS LocalDate) " +
           "ORDER BY fecha ASC")
    List<Object[]> findDailyRefundsByMerchant(
            @Param("merchantId") Integer merchantId,
            @Param("startDate") LocalDateTime startDate);
}