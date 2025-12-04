package com.tpv.backend.repository;

import com.tpv.backend.entity.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    // Ver devoluciones de una transacción específica
    List<Refund> findByTransactionId(Long transactionId);
}