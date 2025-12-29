package com.tpv.backend.service;

import com.tpv.backend.dto.PaymentInitRequest;
import com.tpv.backend.dto.PaymentInitResponse;
import com.tpv.backend.dto.PaymentRequest;
import com.tpv.backend.dto.PaymentResponse;
import com.tpv.backend.entity.Merchant;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.repository.MerchantRepository;
import com.tpv.backend.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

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
                .orElseThrow(() -> new RuntimeException("API Key inválida o comercio no encontrado"));

        if (merchant.getStatus() != Merchant.MerchantStatus.ACTIVE) {
            throw new RuntimeException("El comercio no está activo.");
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
                .paymentUrl(frontendUrl + "/checkout?token=" + tx.getToken())
                .build();
    }

    // FASE PAGO (Desde Frontend)
    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentResponse.PaymentResponseBuilder responseBuilder = PaymentResponse.builder();

        // Buscar la transacción por el TOKEN
        Transaction tx = transactionRepository.findByToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Sesión de pago no válida o expirada"));

        if (tx.getStatus() != Transaction.TransactionStatus.PENDING) {
            throw new RuntimeException("Esta transacción ya ha sido procesada.");
        }

        // Guardar tarjeta
        tx.setCardNumber(request.getCardNumber());

        // Simular Éxito/Fallo (40% de fallo)
        int randomChance = new Random().nextInt(10);
        if (randomChance < 4) {
            tx.setStatus(Transaction.TransactionStatus.FAILED);
            tx.setFailureReason(randomChance % 2 == 0 ? "Saldo insuficiente" : "Tarjeta caducada");
            responseBuilder.success(false);
            responseBuilder.message("Error: " + tx.getFailureReason());
        } else {
            tx.setStatus(Transaction.TransactionStatus.COMPLETED);
            responseBuilder.success(true);
            responseBuilder.message("Pago Aceptado");
        }

        transactionRepository.save(tx);

        responseBuilder.transactionId(tx.getId());
        return responseBuilder.build();
    }

    public Transaction getTransactionByToken(String token) {
        Transaction tx = transactionRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        if (tx.getStatus() != Transaction.TransactionStatus.PENDING) {
            throw new RuntimeException("Esta sesión de pago ya ha expirado o ha sido completada.");
        }

        return tx;
    }

    public Transaction verifyPayment(String token, String apiKeySecret) {
        Transaction tx = transactionRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        if (!tx.getMerchant().getApiKeySecret().equals(apiKeySecret)) {
            throw new RuntimeException("ACCESO DENEGADO: API Key incorrecta para esta transacción.");
        }

        return tx;
    }
}