package com.tpv.backend.controller;

import com.tpv.backend.dto.*;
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

    @PostMapping("/init")
    @Operation(
            summary = "Iniciar Pago (Server-to-Server)",
            description = "Endpoint para que tiendas externas inicien un cobro. Requiere la cabecera 'X-API-KEY'.",
            security = @SecurityRequirement(name = "apiKeyAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Pago iniciado, devuelve URL de redirección"),
                    @ApiResponse(responseCode = "400", description = "API Key inválida o comercio inactivo"),
                    @ApiResponse(responseCode = "429", description = "Demasiadas peticiones. Intente más tarde.")
            }
    )
    public ResponseEntity<PaymentInitResponse> initPayment(
            @RequestHeader("X-API-KEY") String apiKeySecret,
            @Valid @RequestBody PaymentInitRequest request) {

        PaymentInitResponse response = paymentService.initiatePayment(apiKeySecret, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/{token}")
    @Operation(
            summary = "Verificar Token",
            description = "El frontend llama aquí para saber cuánto cobrar. Devuelve datos sin información sensible.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Token válido"),
                    @ApiResponse(responseCode = "429", description = "Demasiadas peticiones. Intente más tarde.")
            }
    )
    public ResponseEntity<CheckoutTransactionResponse> checkToken(@PathVariable String token) {
        return ResponseEntity.ok(paymentService.getTransactionByToken(token));
    }

    @PostMapping("/pay")
    @Operation(
            summary = "Finalizar Pago",
            description = "Recibe token y tarjeta. Procesa el cobro.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Pago procesado"),
                    @ApiResponse(responseCode = "429", description = "Demasiadas peticiones. Intente más tarde.")
            }
    )
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/verify/{token}")
    @Operation(
            summary = "Verificar Estado (Server-to-Server)",
            description = "Endpoint seguro para que las tiendas comprueben si un pago se completó. Devuelve solo el estado y el error (si lo hay).",
            security = @SecurityRequirement(name = "apiKeyAuth"),
            responses = {
                    @ApiResponse(responseCode = "200", description = "Devuelve el estado (COMPLETED, FAILED...)"),
                    @ApiResponse(responseCode = "403", description = "API Key incorrecta")
            }
    )
    public ResponseEntity<PaymentStatusResponse> verifyPayment(
            @PathVariable String token,
            @RequestHeader("X-API-KEY") String apiKeySecret) {

        Transaction tx = paymentService.verifyPayment(token, apiKeySecret);

        PaymentStatusResponse response = new PaymentStatusResponse();
        response.setStatus(tx.getStatus().toString());
        response.setFailureReason(tx.getFailureReason());

        return ResponseEntity.ok(response);
    }
}