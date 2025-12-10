package com.tpv.backend.controller;

import com.tpv.backend.dto.PaymentInitRequest;
import com.tpv.backend.dto.PaymentInitResponse;
import com.tpv.backend.dto.PaymentRequest;
import com.tpv.backend.dto.PaymentResponse;
import com.tpv.backend.entity.Transaction;
import com.tpv.backend.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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

    // ENDPOINT PARA COMPAÑEROS (Server-to-Server)
    @PostMapping("/init")
    @Operation(
            summary = "Iniciar Pago (Integración Externa)",
            description = "Endpoint para que tiendas externas inicien un cobro. Requiere la cabecera 'X-API-KEY'.",
            security = @SecurityRequirement(name = "apiKeyAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Pago iniciado, devuelve URL de redirección"),
                    @ApiResponse(responseCode = "400", description = "API Key inválida o comercio inactivo")
            }
    )
    public ResponseEntity<PaymentInitResponse> initPayment(
            @RequestHeader("X-API-KEY") String apiKeySecret,
            @Valid @RequestBody PaymentInitRequest request) {

        PaymentInitResponse response = paymentService.initiatePayment(apiKeySecret, request);
        return ResponseEntity.ok(response);
    }

    // ENDPOINT PARA FRONTEND (Info del pago)
    @GetMapping("/check/{token}")
    @Operation(summary = "Verificar Token", description = "El frontend llama aquí para saber cuánto cobrar.")
    public ResponseEntity<Transaction> checkToken(@PathVariable String token) {
        return ResponseEntity.ok(paymentService.getTransactionByToken(token));
    }

    // ENDPOINT PARA FRONTEND (Ejecutar cobro)
    @PostMapping("/pay")
    @Operation(summary = "Finalizar Pago", description = "Recibe token y tarjeta. Procesa el cobro.")
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.ok(response);
    }

    // ENDPOINT PARA COMPAÑEROS (Verificar estado del pago)
    @GetMapping("/verify/{token}")
    @Operation(
            summary = "Verificar Estado (Server-to-Server)",
            description = "Endpoint seguro para que las tiendas comprueben si un pago se completó. Requiere X-API-KEY.",
            security = @SecurityRequirement(name = "apiKeyAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Devuelve el estado actual de la transacción"),
                    @ApiResponse(responseCode = "403", description = "API Key incorrecta")
            }
    )
    public ResponseEntity<Transaction> verifyPayment(
            @PathVariable String token,
            @RequestHeader("X-API-KEY") String apiKeySecret) {

        return ResponseEntity.ok(paymentService.verifyPayment(token, apiKeySecret));
    }
}