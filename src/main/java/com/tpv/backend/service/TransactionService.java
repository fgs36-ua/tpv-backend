package com.tpv.backend.service;

import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    // Listar pagos de un comercio específico
    public List<Transaction> getTransactionsByMerchant(Integer merchantId) {
        return transactionRepository.findByMerchantId(merchantId);
    }
}