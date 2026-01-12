package com.tpv.backend.service;

import com.tpv.backend.dto.CheckoutTransactionResponse;
import com.tpv.backend.dto.PaymentInitRequest;
import com.tpv.backend.dto.PaymentInitResponse;
import com.tpv.backend.dto.PaymentRequest;
import com.tpv.backend.dto.PaymentResponse;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TransactionRepository;
import com.tpv.backend.utils.AppConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private MerchantRepository merchantRepository;

    @Value("${frontend.url}")
    private String frontendUrl;

    // FASE INICIAL (Server-to-Server)
    public PaymentInitResponse initiatePayment(String apiKeySecret, PaymentInitRequest request) {
        // Validar Comercio por API Key
        Merchant merchant = merchantRepository.findByApiKeySecret(apiKeySecret)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.API_KEY_INVALID));

        if (merchant.getStatus() != Merchant.MerchantStatus.ACTIVE) {
            throw new RuntimeException(AppConstants.ErrorMessages.MERCHANT_NOT_ACTIVE);
        }

        // Crear Transacción "Pendiente"
        Transaction tx = Transaction.builder()
                .merchant(merchant)
                .amount(BigDecimal.valueOf(request.getAmount()))
                .callbackUrl(request.getCallbackUrl())
                .externalReference(request.getExternalReference())
                .token(UUID.randomUUID().toString())
                .status(Transaction.TransactionStatus.PENDING)
                .build();

        transactionRepository.save(tx);

        // Devolver la URL de tu Frontend
        return PaymentInitResponse.builder()
                .token(tx.getToken())
                // Url del frontend donde el cliente hará el pago
                .paymentUrl(frontendUrl + AppConstants.Business.PATH_CHECKOUT + tx.getToken())
                .build();
    }

    // FASE PAGO (Desde Frontend)
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentResponse.PaymentResponseBuilder responseBuilder = PaymentResponse.builder();

        // Buscar la transacción por el TOKEN con bloqueo pesimista
        Transaction tx = transactionRepository.findWithLockByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.PAYMENT_SESSION_INVALID));

        if (tx.getStatus() != Transaction.TransactionStatus.PENDING) {
            throw new RuntimeException(AppConstants.ErrorMessages.TRANSACTION_PROCESSED);
        }

        // Guardar tarjeta
        tx.setCardNumber(request.getCardNumber());

        // Simular Éxito/Fallo (40% de fallo)
        if (new Random().nextInt(100) < AppConstants.Business.PAYMENT_FAILURE_CHANCE_PERCENT) {
            tx.setStatus(Transaction.TransactionStatus.FAILED);
            tx.setFailureReason(new Random().nextBoolean() ? AppConstants.Business.PAYMENT_FAIL_REASON_BALANCE : AppConstants.Business.PAYMENT_FAIL_REASON_EXPIRED);
            responseBuilder.success(false);
            responseBuilder.message(AppConstants.InfoMessages.PAYMENT_ERROR_PREFIX + tx.getFailureReason());
        } else {
            tx.setStatus(Transaction.TransactionStatus.COMPLETED);
            responseBuilder.success(true);
            responseBuilder.message(AppConstants.InfoMessages.PAYMENT_ACCEPTED);
        }

        transactionRepository.save(tx);

        responseBuilder.transactionId(tx.getId());
        return responseBuilder.build();
    }

    public CheckoutTransactionResponse getTransactionByToken(String token) {
        Transaction tx = transactionRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TOKEN_INVALID));

        if (tx.getStatus() != Transaction.TransactionStatus.PENDING) {
            throw new RuntimeException(AppConstants.ErrorMessages.PAYMENT_SESSION_EXPIRED);
        }

        return CheckoutTransactionResponse.builder()
                .merchantFiscalName(tx.getMerchant().getFiscalName())
                .amount(tx.getAmount())
                .currency(tx.getCurrency())
                .status(tx.getStatus().toString())
                .callbackUrl(tx.getCallbackUrl())
                .externalReference(tx.getExternalReference())
                .createdAt(tx.getCreatedAt())
                .build();
    }

    public Transaction verifyPayment(String token, String apiKeySecret) {
        Transaction tx = transactionRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException(AppConstants.ErrorMessages.TRANSACTION_NOT_FOUND));

        if (!tx.getMerchant().getApiKeySecret().equals(apiKeySecret)) {
            throw new RuntimeException(AppConstants.ErrorMessages.API_KEY_ACCESS_DENIED);
        }

        return tx;
    }
}