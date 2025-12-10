package com.tpv.backend.controller;

import com.tpv.backend.entity.Transaction;
import com.tpv.backend.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
    @Operation(summary = "Listar movimientos", description = "Obtiene las transacciones paginadas. Params: page=0, size=10, sort=createdAt,desc")
    public ResponseEntity<Page<Transaction>> getTransactions(
            @RequestParam Integer merchantId,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(transactionService.getTransactionsByMerchant(merchantId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver detalle", description = "Obtiene los datos completos de una transacción específica.")
    public ResponseEntity<Transaction> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }
}