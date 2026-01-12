package com.tpv.backend.repository;

import com.tpv.backend.entity.Transaction;
import com.tpv.backend.entity.Transaction.TransactionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByMerchantId(Integer merchantId, Pageable pageable);

    Page<Transaction> findByMerchantIdAndStatus(Integer merchantId, TransactionStatus status, Pageable pageable);

    Optional<Transaction> findByToken(String token);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Transaction> findWithLockById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Transaction> findWithLockByToken(String token);
}