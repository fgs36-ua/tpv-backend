package com.tpv.backend.repository;

import com.tpv.backend.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByMerchantId(Integer merchantId, Pageable pageable);

    Optional<Transaction> findByToken(String token);
}