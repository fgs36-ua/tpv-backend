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
        Merchant merchant = merchantRepository.findAll().stream()
                .filter(m -> apiKeySecret.equals(m.getApiKeySecret()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("API Key inválida o comercio no encontrado"));

        if (merchant.getStatus() != Merchant.MerchantStatus.ACTIVE) {
            throw new RuntimeException("El comercio no está activo.");
        }

        // Crear Transacción "Pendiente"
        Transaction tx = new Transaction();
        tx.setMerchant(merchant);
        tx.setAmount(BigDecimal.valueOf(request.getAmount()));
        tx.setCallbackUrl(request.getCallbackUrl());
        tx.setExternalReference(request.getExternalReference());
        tx.setToken(UUID.randomUUID().toString());
        tx.setStatus(Transaction.TransactionStatus.PENDING);

        transactionRepository.save(tx);

        // Devolver la URL de tu Frontend
        PaymentInitResponse response = new PaymentInitResponse();
        response.setToken(tx.getToken());
        // Url del frontend donde el cliente hará el pago
        response.setPaymentUrl(frontendUrl + "/checkout?token=" + tx.getToken());

        return response;
    }

    // FASE PAGO (Desde Frontend)
    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();

        // Buscar la transacción por el TOKEN
        Transaction tx = transactionRepository.findAll().stream()
                .filter(t -> t.getToken().equals(request.getToken()))
                .findFirst()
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
            response.setSuccess(false);
            response.setMessage("Error: " + tx.getFailureReason());
        } else {
            tx.setStatus(Transaction.TransactionStatus.COMPLETED);
            response.setSuccess(true);
            response.setMessage("Pago Aceptado");
        }

        transactionRepository.save(tx);

        response.setTransactionId(tx.getId());
        return response;
    }

    // Método auxiliar para que el Frontend recupere el importe antes de pagar
    public Transaction getTransactionByToken(String token) {
        Transaction tx = transactionRepository.findAll().stream()
                .filter(t -> t.getToken().equals(token))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        // Si la transacción ya no está pendiente, no mostramos detalles públicamente
        if (tx.getStatus() != Transaction.TransactionStatus.PENDING) {
            throw new RuntimeException("Esta sesión de pago ya ha expirado o ha sido completada.");
        }

        return tx;
    }

    // Las tiendas llaman aquí para preguntar: "¿El token X está pagado?"
    public Transaction verifyPayment(String token, String apiKeySecret) {
        // Buscar transacción
        Transaction tx = transactionRepository.findAll().stream()
                .filter(t -> t.getToken().equals(token))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        // Comprobar que quien pregunta es el dueño
        if (!tx.getMerchant().getApiKeySecret().equals(apiKeySecret)) {
            throw new RuntimeException("ACCESO DENEGADO: API Key incorrecta para esta transacción.");
        }

        return tx;
    }
}