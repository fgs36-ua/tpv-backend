package com.tpv.backend.service;

import com.tpv.backend.dto.RefundDetail;
import com.tpv.backend.dto.RefundRequest;
import com.tpv.backend.dto.RefundResponse;
import com.tpv.backend.dto.TransactionRefundsResponse;
import com.tpv.backend.entity.Refund;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.RefundRepository;
import com.tpv.backend.repository.TransactionRepository;
import com.tpv.backend.utils.AppConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RefundService {

    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private TransactionRepository transactionRepository;

    @Transactional
    public RefundResponse processRefund(RefundRequest request) {
        // Buscamos la transacción original con bloqueo pesimista
        Transaction tx = transactionRepository.findWithLockById(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TRANSACTION_NOT_FOUND));

        // La transacción pertenece al comercio que está logueado?
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        // Obtenemos el email del dueño de esa transacción
        String emailDueñoTransaccion = tx.getMerchant().getContactEmail();

        if (!emailDueñoTransaccion.equals(emailLogueado)) {
            throw new RuntimeException(AppConstants.ErrorMessages.REFUND_ACCESS_DENIED);
        }

        // Validar que la transacción esté completada o parcialmente reembolsada
        if (tx.getStatus() != Transaction.TransactionStatus.COMPLETED &&
            tx.getStatus() != Transaction.TransactionStatus.PARTIALLY_REFUNDED) {
            throw new RuntimeException(AppConstants.ErrorMessages.REFUND_ONLY_COMPLETED);
        }

        // Calcular cuánto se ha devuelto ya
        BigDecimal alreadyRefunded = refundRepository.findByTransactionId(tx.getId()).stream()
                .map(Refund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Verificar que no se pasen del total
        if (alreadyRefunded.add(request.getAmount()).compareTo(tx.getAmount()) > 0) {
            throw new RuntimeException(AppConstants.ErrorMessages.REFUND_EXCEEDS_AMOUNT);
        }

        // Creamos el reembolso
        Refund refund = Refund.builder()
                .transaction(tx)
                .amount(request.getAmount())
                .reason(request.getReason())
                .build();

        // Actualizar estado de transacción según sea devolución total o parcial
        BigDecimal totalRefunded = alreadyRefunded.add(request.getAmount());
        if (totalRefunded.compareTo(tx.getAmount()) == 0) {
            tx.setStatus(Transaction.TransactionStatus.REFUNDED);
        } else {
            tx.setStatus(Transaction.TransactionStatus.PARTIALLY_REFUNDED);
        }
        transactionRepository.save(tx);

        Refund savedRefund = refundRepository.save(refund);

        return buildRefundResponse(savedRefund, tx, totalRefunded);
    }

    @Transactional
    public RefundResponse processExternalRefund(String apiKeySecret, String token, BigDecimal amount) {
        // Buscar Transacción por Token con bloqueo pesimista para evitar race conditions
        Transaction tx = transactionRepository.findWithLockByToken(token)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TRANSACTION_OR_TOKEN_INVALID));

        // Verificar que la API Key es del dueño de la transacción
        if (!tx.getMerchant().getApiKeySecret().equals(apiKeySecret)) {
            throw new RuntimeException(AppConstants.ErrorMessages.API_KEY_ACCESS_DENIED);
        }

        // Validar estado (solo se devuelve lo cobrado o parcialmente reembolsado)
        if (tx.getStatus() != Transaction.TransactionStatus.COMPLETED &&
            tx.getStatus() != Transaction.TransactionStatus.PARTIALLY_REFUNDED) {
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

        // Actualizar estado de transacción según sea devolución total o parcial
        BigDecimal totalRefunded = alreadyRefunded.add(amount);
        if (totalRefunded.compareTo(tx.getAmount()) == 0) {
            tx.setStatus(Transaction.TransactionStatus.REFUNDED);
        } else {
            tx.setStatus(Transaction.TransactionStatus.PARTIALLY_REFUNDED);
        }
        transactionRepository.save(tx);

        Refund savedRefund = refundRepository.save(refund);

        return buildRefundResponse(savedRefund, tx, totalRefunded);
    }

    private RefundResponse buildRefundResponse(Refund refund, Transaction tx, BigDecimal totalRefunded) {
        return RefundResponse.builder()
                .id(refund.getId())
                .amount(refund.getAmount())
                .totalRefunded(totalRefunded)
                .transactionAmount(tx.getAmount())
                .reason(refund.getReason())
                .transactionStatus(tx.getStatus().name())
                .createdAt(refund.getCreatedAt())
                .build();
    }

    public TransactionRefundsResponse getRefundsByTransaction(Long transactionId) {
        // Verificar que el usuario tiene acceso a esta transacción
        String emailLogueado = SecurityContextHolder.getContext().getAuthentication().getName();

        Transaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TRANSACTION_NOT_FOUND));

        if (!tx.getMerchant().getContactEmail().equals(emailLogueado)) {
            throw new RuntimeException(AppConstants.ErrorMessages.REFUND_ACCESS_DENIED);
        }

        // Obtener todos los reembolsos de esta transacción
        List<Refund> refunds = refundRepository.findByTransactionId(transactionId);

        // Calcular totales
        BigDecimal totalRefunded = refunds.stream()
                .map(Refund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal availableToRefund = tx.getAmount().subtract(totalRefunded);

        // Convertir a DTOs
        List<RefundDetail> refundDetails = refunds.stream()
                .map(r -> RefundDetail.builder()
                        .id(r.getId())
                        .amount(r.getAmount())
                        .reason(r.getReason())
                        .createdAt(r.getCreatedAt())
                        .build())
                .toList();

        return TransactionRefundsResponse.builder()
                .transactionId(tx.getId())
                .transactionAmount(tx.getAmount())
                .totalRefunded(totalRefunded)
                .availableToRefund(availableToRefund)
                .transactionStatus(tx.getStatus().name())
                .refunds(refundDetails)
                .build();
    }
}