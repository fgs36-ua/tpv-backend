package com.tpv.backend.service;

import com.tpv.backend.dto.RefundRequest;
import com.tpv.backend.entity.Refund;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.RefundRepository;
import com.tpv.backend.repository.TransactionRepository;
import com.tpv.backend.utils.AppConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class RefundService {

    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private TransactionRepository transactionRepository;

    public Refund processRefund(RefundRequest request) {
        // 1. Buscamos la transacción original
        Transaction tx = transactionRepository.findById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TRANSACTION_NOT_FOUND));

        // 2. SEGURIDAD: ¿La transacción pertenece al comercio que está logueado?
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // Obtenemos el email del dueño de esa transacción
        String emailDueñoTransaccion = tx.getMerchant().getContactEmail();

        if (!emailDueñoTransaccion.equals(emailLogueado)) {
            throw new RuntimeException(AppConstants.ErrorMessages.REFUND_ACCESS_DENIED);
        }

        // 3. Todo correcto, creamos el reembolso
        Refund refund = Refund.builder()
                .transaction(tx)
                .amount(request.getAmount())
                .reason(request.getReason())
                .build();

        tx.setStatus(Transaction.TransactionStatus.REFUNDED);
        transactionRepository.save(tx);

        return refundRepository.save(refund);
    }

    public Refund processExternalRefund(String apiKeySecret, String token, BigDecimal amount) {
        // Buscar Transacción por Token
        Transaction tx = transactionRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TRANSACTION_OR_TOKEN_INVALID));

        // Verificar que la API Key es del dueño de la transacción
        if (!tx.getMerchant().getApiKeySecret().equals(apiKeySecret)) {
            throw new RuntimeException(AppConstants.ErrorMessages.API_KEY_ACCESS_DENIED);
        }

        // Validar estado (solo se devuelve lo cobrado)
        if (tx.getStatus() != Transaction.TransactionStatus.COMPLETED) {
            throw new RuntimeException(AppConstants.ErrorMessages.REFUND_ONLY_COMPLETED);
        }

        // Calcular cuánto se ha devuelto ya
        BigDecimal alreadyRefunded = refundRepository.findByTransactionId(tx.getId()).stream()
                .map(Refund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Verificar que no se pasen del total
        if (alreadyRefunded.add(amount).compareTo(tx.getAmount()) > 0) {
            throw new RuntimeException(AppConstants.ErrorMessages.REFUND_EXCEEDS_AMOUNT);
        }

        // Crear el reembolso
        Refund refund = Refund.builder()
                .transaction(tx)
                .amount(amount)
                .reason(AppConstants.Business.REFUND_REASON_API)
                .build();

        // Actualizar estado de transacción si es devolución total
        if (alreadyRefunded.add(amount).compareTo(tx.getAmount()) == 0) {
            tx.setStatus(Transaction.TransactionStatus.REFUNDED);
            transactionRepository.save(tx);
        }

        return refundRepository.save(refund);
    }
}