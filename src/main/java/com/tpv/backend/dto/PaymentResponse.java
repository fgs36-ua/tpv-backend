package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta del procesamiento de un pago")
public class PaymentResponse {
    @Schema(description = "Indica si el pago fue procesado exitosamente", example = "true")
    private boolean success;

    @Schema(description = "Mensaje descriptivo del resultado", example = "Pago aceptado")
    private String message;

    @Schema(description = "ID de la transacción procesada", example = "12345")
    private Long transactionId;
}