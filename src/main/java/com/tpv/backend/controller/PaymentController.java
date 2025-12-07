package com.tpv.backend.controller;

import com.tpv.backend.dto.PaymentRequest;
import com.tpv.backend.dto.PaymentResponse;
import com.tpv.backend.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments") // URL base
@Tag(name = "Pasarela de Pagos", description = "Operaciones para procesar cobros (Perfil Comprador)")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/pay")
    @Operation(summary = "Realizar un pago", description = "Recibe tarjeta y monto. Tiene un 40% de probabilidad de fallo simulado.")
    public ResponseEntity<PaymentResponse> pay(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.ok(response);
    }
}