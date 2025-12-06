package com.tpv.backend.service;

import com.tpv.backend.dto.RefundRequest;
import com.tpv.backend.entity.Refund;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.RefundRepository;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RefundService {

    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private TransactionRepository transactionRepository;

    public Refund processRefund(RefundRequest request) {
        // 1. Buscamos la transacción original
        Transaction tx = transactionRepository.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        // 2. Creamos el reembolso
        Refund refund = new Refund();
        refund.setTransaction(tx);
        refund.setAmount(request.getAmount());
        refund.setReason(request.getReason());

        // 3. Actualizamos el estado de la transacción a REFUNDED (Opcional, o parcial)
        tx.setStatus(Transaction.TransactionStatus.REFUNDED);
        transactionRepository.save(tx);

        return refundRepository.save(refund);
    }
}