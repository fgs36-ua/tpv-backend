package com.tpv.backend.repository;

import com.tpv.backend.entity.Transaction;
import com.tpv.backend.entity.Transaction.TransactionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByMerchantId(Integer merchantId, Pageable pageable);

    Page<Transaction> findByMerchantIdAndStatus(Integer merchantId, TransactionStatus status, Pageable pageable);

    Optional<Transaction> findByToken(String token);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Transaction> findWithLockById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Transaction> findWithLockByToken(String token);

    // Obtiene ingresos agrupados por día para transacciones que generaron dinero
    @Query("SELECT CAST(t.createdAt AS LocalDate) as fecha, SUM(t.amount) as total " +
           "FROM Transaction t " +
           "WHERE t.merchant.id = :merchantId " +
           "AND t.status IN :statuses " +
           "AND t.createdAt >= :startDate " +
           "GROUP BY CAST(t.createdAt AS LocalDate) " +
           "ORDER BY fecha ASC")
    List<Object[]> findDailyIncomeByMerchant(
            @Param("merchantId") Integer merchantId,
            @Param("statuses") List<TransactionStatus> statuses,
            @Param("startDate") LocalDateTime startDate);

    // Cuenta transacciones y suma montos agrupados por estado
    @Query("SELECT t.status, COUNT(t), SUM(t.amount) " +
           "FROM Transaction t " +
           "WHERE t.merchant.id = :merchantId " +
           "AND t.createdAt >= :startDate " +
           "GROUP BY t.status")
    List<Object[]> findStatusDistributionByMerchant(
            @Param("merchantId") Integer merchantId,
            @Param("startDate") LocalDateTime startDate);
}