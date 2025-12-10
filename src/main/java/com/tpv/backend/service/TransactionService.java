package com.tpv.backend.service;

import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private MerchantRepository merchantRepository;

    public Page<Transaction> getTransactionsByMerchant(Integer merchantId, Pageable pageable) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchantLogueado = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Usuario no identificado"));

        if (!merchantLogueado.getId().equals(merchantId)) {
            throw new RuntimeException("ACCESO DENEGADO: No puedes ver transacciones de otro comercio.");
        }

        return transactionRepository.findByMerchantId(merchantId, pageable);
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