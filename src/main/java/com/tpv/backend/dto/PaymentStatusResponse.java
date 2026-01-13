package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Estado actual de una transacción de pago")
public class PaymentStatusResponse {
    @Schema(description = "Estado actual de la transacción", example = "COMPLETED")
    private String status;

    @Schema(description = "Motivo del error (si aplica)", example = "Saldo insuficiente")
    private String failureReason;
}