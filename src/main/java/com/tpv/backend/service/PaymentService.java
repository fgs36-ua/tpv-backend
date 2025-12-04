package com.tpv.backend.service;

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

@Service
public class PaymentService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private MerchantRepository merchantRepository;

    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentResponse response = new PaymentResponse();

        // 1. Buscamos el comercio
        Merchant merchant = merchantRepository.findById(request.getMerchantId())
                .orElseThrow(() -> new RuntimeException("Comercio no encontrado"));

        // 2. Creamos la transacción inicial
        Transaction tx = new Transaction();
        tx.setMerchant(merchant);
        tx.setAmount(BigDecimal.valueOf(request.getAmount()));
        // Guardamos solo los últimos 4 dígitos (Simulado)
        String card = request.getCardNumber();
        tx.setCardLastFour(card.length() > 4 ? card.substring(card.length() - 4) : "0000");

        // 3. REGLA DE ORO: Simulador de fallos (40% de probabilidad de error)
        // Generamos un número del 0 al 9
        int randomChance = new Random().nextInt(10);

        if (randomChance < 4) {
            // 0, 1, 2, 3 -> Falla (40%)
            tx.setStatus(Transaction.TransactionStatus.FAILED);
            // Alternamos mensajes de error para variar
            tx.setFailureReason(randomChance % 2 == 0 ? "Saldo insuficiente" : "Tarjeta caducada");

            response.setSuccess(false);
            response.setMessage("Error en el pago: " + tx.getFailureReason());
        } else {
            // 4, 5, 6, 7, 8, 9 -> Éxito (60%)
            tx.setStatus(Transaction.TransactionStatus.COMPLETED);
            response.setSuccess(true);
            response.setMessage("Pago Aceptado");
        }

        // 4. Guardamos en Base de Datos
        transactionRepository.save(tx);

        response.setTransactionId(tx.getId());
        return response;
    }
}