package com.tpv.backend.controller;

import com.tpv.backend.dto.RefundRequest;
import com.tpv.backend.entity.Refund;
import com.tpv.backend.service.RefundService;
import io.swagger.v3.oas.annotations.Operation;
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

    @PostMapping
    @Operation(summary = "Emitir un reembolso", description = "Crea una devolución asociada a una transacción previa.")
    public ResponseEntity<Refund> createRefund(@Valid @RequestBody RefundRequest request) {
        Refund refund = refundService.processRefund(request);
        return ResponseEntity.ok(refund);
    }
}