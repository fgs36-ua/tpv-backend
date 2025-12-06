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

    // Nuevo: Ver detalle de una transacción (con seguridad)
    public Transaction getTransactionById(Long id) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        // SEGURIDAD (IDOR): Solo el dueño puede verla
        if (!transaction.getMerchant().getContactEmail().equals(emailLogueado)) {
            throw new RuntimeException("ACCESO DENEGADO: No puedes ver esta transacción.");
        }

        return transaction;
    }
}