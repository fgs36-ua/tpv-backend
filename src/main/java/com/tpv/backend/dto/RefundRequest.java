package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para procesar un reembolso")
public class RefundRequest {
    @NotNull
    @Schema(description = "ID de la transacción a reembolsar", example = "12345")
    private Long transactionId;

    @NotNull
    @Positive
    @Schema(description = "Importe a reembolsar", example = "25.50")
    private BigDecimal amount;

    @Schema(description = "Motivo del reembolso (opcional)", example = "Producto defectuoso")
    private String reason;
}