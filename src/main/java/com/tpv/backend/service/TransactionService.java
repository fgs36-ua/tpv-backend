package com.tpv.backend.service;

import com.tpv.backend.dto.CheckoutTransactionResponse;
import com.tpv.backend.dto.TransactionResponse;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private MerchantRepository merchantRepository;

    public Page<TransactionResponse> getTransactionsByMerchant(Integer merchantId, Pageable pageable) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Merchant merchantLogueado = merchantRepository.findByContactEmail(emailLogueado)
                .orElseThrow(() -> new RuntimeException("Usuario no identificado"));

        if (!merchantLogueado.getId().equals(merchantId)) {
            throw new RuntimeException("ACCESO DENEGADO: No puedes ver transacciones de otro comercio.");
        }

        Page<Transaction> transactions = transactionRepository.findByMerchantId(merchantId, pageable);
        return transactions.map(this::toTransactionResponse);
    }

    public TransactionResponse getTransactionById(Long id) {
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        if (!transaction.getMerchant().getContactEmail().equals(emailLogueado)) {
            throw new RuntimeException("ACCESO DENEGADO: No puedes ver esta transacción.");
        }

        return toTransactionResponse(transaction);
    }

    public TransactionResponse toTransactionResponse(Transaction tx) {
        return TransactionResponse.builder()
                .id(tx.getId())
                .merchantFiscalName(tx.getMerchant().getFiscalName())
                .amount(tx.getAmount())
                .currency(tx.getCurrency())
                .cardLast4(maskCardNumber(tx.getCardNumber()))
                .status(tx.getStatus().toString())
                .failureReason(tx.getFailureReason())
                .externalReference(tx.getExternalReference())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    public CheckoutTransactionResponse toCheckoutResponse(Transaction tx) {
        return CheckoutTransactionResponse.builder()
                .merchantFiscalName(tx.getMerchant().getFiscalName())
                .amount(tx.getAmount())
                .currency(tx.getCurrency())
                .status(tx.getStatus().toString())
                .callbackUrl(tx.getCallbackUrl())
                .externalReference(tx.getExternalReference())
                .build();
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return null;
        }
        return cardNumber.substring(cardNumber.length() - 4);
    }
}