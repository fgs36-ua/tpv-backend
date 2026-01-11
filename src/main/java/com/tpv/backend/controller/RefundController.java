package com.tpv.backend.controller;

import com.tpv.backend.dto.ExternalRefundRequest;
import com.tpv.backend.dto.RefundRequest;
import com.tpv.backend.dto.RefundResponse;
import com.tpv.backend.dto.TransactionRefundsResponse;
import com.tpv.backend.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/refunds")
@Tag(name = "Devoluciones", description = "Gestión de reembolsos a clientes")
public class RefundController {

    @Autowired
    private RefundService refundService;

    @GetMapping("/transaction/{transactionId}")
    @Operation(summary = "Obtener reembolsos de una transacción", 
               description = "Devuelve el historial de reembolsos y el monto disponible para devolver.")
    public ResponseEntity<TransactionRefundsResponse> getRefundsByTransaction(@PathVariable Long transactionId) {
        TransactionRefundsResponse response = refundService.getRefundsByTransaction(transactionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Emitir un reembolso", description = "Crea una devolución asociada a una transacción previa.")
    public ResponseEntity<RefundResponse> createRefund(@Valid @RequestBody RefundRequest request) {
        RefundResponse response = refundService.processRefund(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/external")
    @Operation(
            summary = "Reembolso (Server-to-Server)",
            description = "Permite a una tienda externa ejecutar una devolución usando su API Key y el token de pago.",
            security = @SecurityRequirement(name = "apiKeyAuth"),
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Reembolso procesado"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Demasiadas peticiones. Intente más tarde.")
            }
    )
    public ResponseEntity<RefundResponse> createExternalRefund(
            @RequestHeader("X-API-KEY") String apiKey,
            @Valid @RequestBody ExternalRefundRequest request) {

        RefundResponse response = refundService.processExternalRefund(apiKey, request.getTransactionToken(), request.getAmount());
        return ResponseEntity.ok(response);
    }
}