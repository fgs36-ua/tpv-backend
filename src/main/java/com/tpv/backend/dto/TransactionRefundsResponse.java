package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con información de reembolsos de una transacción")
public class TransactionRefundsResponse {
    @Schema(description = "ID de la transacción", example = "12345")
    private Long transactionId;

    @Schema(description = "Importe original de la transacción", example = "100.00")
    private BigDecimal transactionAmount;

    @Schema(description = "Total ya reembolsado", example = "25.00")
    private BigDecimal totalRefunded;

    @Schema(description = "Importe disponible para reembolsar", example = "75.00")
    private BigDecimal availableToRefund;

    @Schema(description = "Estado actual de la transacción", example = "PARTIALLY_REFUNDED")
    private String transactionStatus;

    @Schema(description = "Lista de reembolsos realizados")
    private List<RefundDetail> refunds;
}
