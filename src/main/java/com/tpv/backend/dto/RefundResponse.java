package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta tras procesar un reembolso")
public class RefundResponse {
    @Schema(description = "ID del reembolso", example = "1")
    private Long id;

    @Schema(description = "Importe del reembolso", example = "25.50")
    private BigDecimal amount;

    @Schema(description = "Total reembolsado hasta ahora en la transacción", example = "50.00")
    private BigDecimal totalRefunded;

    @Schema(description = "Importe original de la transacción", example = "100.00")
    private BigDecimal transactionAmount;

    @Schema(description = "Motivo del reembolso", example = "Producto defectuoso")
    private String reason;

    @Schema(description = "Estado actual de la transacción", example = "PARTIALLY_REFUNDED")
    private String transactionStatus;

    @Schema(description = "Fecha de creación del reembolso")
    private LocalDateTime createdAt;
}
