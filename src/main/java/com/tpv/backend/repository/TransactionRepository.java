package com.tpv.backend.repository;

import com.tpv.backend.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Buscar todas las transacciones de un comercio concreto (por su ID)
    List<Transaction> findByMerchantId(Integer merchantId);
}