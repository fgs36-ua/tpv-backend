package com.tpv.backend.service;

import com.tpv.backend.dto.RefundRequest;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Refund;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.RefundRepository;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class RefundService {

    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private MerchantRepository merchantRepository;

    public Refund processRefund(RefundRequest request) {
        // 1. Buscamos la transacción original
        Transaction tx = transactionRepository.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        // 2. SEGURIDAD: ¿La transacción pertenece al comercio que está logueado?
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // Obtenemos el email del dueño de esa transacción
        String emailDueñoTransaccion = tx.getMerchant().getContactEmail();

        if (!emailDueñoTransaccion.equals(emailLogueado)) {
            throw new RuntimeException("ACCESO DENEGADO: No puedes reembolsar una transacción que no es tuya.");
        }

        // 3. Todo correcto, creamos el reembolso
        Refund refund = new Refund();
        refund.setTransaction(tx);
        refund.setAmount(request.getAmount());
        refund.setReason(request.getReason());

        tx.setStatus(Transaction.TransactionStatus.REFUNDED);
        transactionRepository.save(tx);

        return refundRepository.save(refund);
    }
}