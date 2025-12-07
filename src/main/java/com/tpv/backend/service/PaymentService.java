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

import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private MerchantRepository merchantRepository;

    // --- 1. FASE INICIAL (Server-to-Server) ---
    // Tus compañeros llaman aquí con su API Key Secreta
    public PaymentInitResponse initiatePayment(String apiKeySecret, PaymentInitRequest request) {
        // A. Validar Comercio por API Key
        Merchant merchant = merchantRepository.findAll().stream()
                .filter(m -> apiKeySecret.equals(m.getApiKeySecret()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("API Key inválida o comercio no encontrado"));

        if (merchant.getStatus() != Merchant.MerchantStatus.ACTIVE) {
            throw new RuntimeException("El comercio no está activo.");
        }

        // B. Crear Transacción "Pendiente"
        Transaction tx = new Transaction();
        tx.setMerchant(merchant);
        tx.setAmount(BigDecimal.valueOf(request.getAmount()));
        tx.setCallbackUrl(request.getCallbackUrl());
        tx.setExternalReference(request.getExternalReference());
        tx.setToken(UUID.randomUUID().toString()); // Generamos token único
        tx.setStatus(Transaction.TransactionStatus.PENDING);

        transactionRepository.save(tx);

        // C. Devolver la URL de tu Frontend
        PaymentInitResponse response = new PaymentInitResponse();
        response.setToken(tx.getToken());
        // OJO: Aquí pondrás la URL de tu Vercel cuando la tengas. De momento pon localhost.
        response.setPaymentUrl("http://localhost:5173/pay?token=" + tx.getToken());

        return response;
    }

    // --- 2. FASE PAGO (Desde tu Frontend Vue) ---
    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();

        // A. Buscar la transacción por el TOKEN (no por ID)
        Transaction tx = transactionRepository.findAll().stream()
                .filter(t -> t.getToken().equals(request.getToken()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Sesión de pago no válida o expirada"));

        if (tx.getStatus() != Transaction.TransactionStatus.PENDING) {
            throw new RuntimeException("Esta transacción ya ha sido procesada.");
        }

        // B. Guardar tarjeta (simulada)
        String card = request.getCardNumber();
        tx.setCardLastFour(card.length() > 4 ? card.substring(card.length() - 4) : "0000");

        // C. Simular Éxito/Fallo (Regla del 40%)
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
        return transactionRepository.findAll().stream()
                .filter(t -> t.getToken().equals(token))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Token inválido"));
    }
}