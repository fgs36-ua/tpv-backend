package com.tpv.backend.controller;

import com.tpv.backend.dto.PaymentInitRequest;
import com.tpv.backend.dto.PaymentInitResponse;
import com.tpv.backend.dto.PaymentRequest;
import com.tpv.backend.dto.PaymentResponse;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Pasarela de Pagos", description = "Operaciones para procesar cobros")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    // 1. ENDPOINT PARA TUS COMPAÑEROS (Server-to-Server)
    @PostMapping("/init")
    @Operation(summary = "Iniciar Pago (Para Comercios)", description = "Recibe importe y callback. Devuelve la URL de la pasarela.")
    public ResponseEntity<PaymentInitResponse> initPayment(
            @RequestHeader("X-API-KEY") String apiKeySecret,
            @Valid @RequestBody PaymentInitRequest request) {

        PaymentInitResponse response = paymentService.initiatePayment(apiKeySecret, request);
        return ResponseEntity.ok(response);
    }

    // 2. ENDPOINT PARA TU FRONTEND (Info del pago)
    @GetMapping("/check/{token}")
    @Operation(summary = "Verificar Token", description = "El frontend llama aquí para saber cuánto cobrar.")
    public ResponseEntity<Transaction> checkToken(@PathVariable String token) {
        return ResponseEntity.ok(paymentService.getTransactionByToken(token));
    }

    // 3. ENDPOINT PARA TU FRONTEND (Ejecutar cobro)
    @PostMapping("/pay")
    @Operation(summary = "Finalizar Pago", description = "Recibe token y tarjeta. Procesa el cobro.")
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.ok(response);
    }
}