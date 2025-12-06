package com.tpv.backend.controller;

import com.tpv.backend.entity.Transaction;
import com.tpv.backend.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Historial de Transacciones", description = "Consultas para el Dashboard del Comercio")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Listar movimientos", description = "Obtiene todas las transacciones de un comercio (pasando su merchantId)")
    public ResponseEntity<List<Transaction>> getTransactions(@RequestParam Integer merchantId) {
        List<Transaction> transactions = transactionService.getTransactionsByMerchant(merchantId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver detalle", description = "Obtiene los datos completos de una transacción específica.")
    public ResponseEntity<Transaction> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }
}