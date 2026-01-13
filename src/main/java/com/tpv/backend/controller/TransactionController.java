package com.tpv.backend.controller;

import com.tpv.backend.dto.ChartStatsResponse;
import com.tpv.backend.dto.StatusDistributionResponse;
import com.tpv.backend.dto.TransactionResponse;
import com.tpv.backend.entity.Transaction.TransactionStatus;
import com.tpv.backend.service.TransactionService;
import com.tpv.backend.service.TransactionStatsService;
import com.tpv.backend.service.TransactionStatsService.StatsPeriod;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Historial de Transacciones", description = "Consultas para el Dashboard del Comercio")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionStatsService transactionStatsService;

    @GetMapping
    @Operation(summary = "Listar movimientos", description = "Obtiene las transacciones paginadas. Params: page=0, size=10, sort=createdAt,desc. Filtro opcional: status (PENDING, COMPLETED, FAILED, REFUNDED, PARTIALLY_REFUNDED)")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @RequestParam Integer merchantId,
            @RequestParam(required = false) TransactionStatus status,
            @ParameterObject @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(transactionService.getTransactionsByMerchant(merchantId, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver detalle", description = "Obtiene los datos de una transacción específica.")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }

    @GetMapping("/stats/chart")
    @Operation(
        summary = "Estadísticas para gráfica de líneas",
        description = "Obtiene ingresos diarios, reembolsos y neto para mostrar en gráfica de líneas/barras. " +
                      "Períodos disponibles: WEEK (7 días), MONTH (30 días), YEAR (365 días), ALL (todo el histórico)"
    )
    public ResponseEntity<ChartStatsResponse> getChartStats(
            @RequestParam Integer merchantId,
            @Parameter(description = "Período de tiempo: WEEK, MONTH, YEAR, ALL")
            @RequestParam(defaultValue = "MONTH") StatsPeriod period) {

        return ResponseEntity.ok(transactionStatsService.getChartStats(merchantId, period));
    }

    @GetMapping("/stats/distribution")
    @Operation(
        summary = "Distribución de estados para gráfica de pie",
        description = "Obtiene el conteo y monto de transacciones agrupadas por estado " +
                      "(COMPLETED, PENDING, FAILED, REFUNDED, PARTIALLY_REFUNDED) para mostrar en gráfica de pie"
    )
    public ResponseEntity<StatusDistributionResponse> getStatusDistribution(
            @RequestParam Integer merchantId,
            @Parameter(description = "Período de tiempo: WEEK, MONTH, YEAR, ALL")
            @RequestParam(defaultValue = "MONTH") StatsPeriod period) {

        return ResponseEntity.ok(transactionStatsService.getStatusDistribution(merchantId, period));
    }
}