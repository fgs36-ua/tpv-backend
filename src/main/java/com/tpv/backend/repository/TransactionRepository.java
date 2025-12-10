package com.tpv.backend.repository;

import com.tpv.backend.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Buscar todas las transacciones de un comercio concreto (por su ID)
    Page<Transaction> findByMerchantId(Integer merchantId, Pageable pageable);
}