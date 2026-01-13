package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detalle de un reembolso individual")
public class RefundDetail {
    @Schema(description = "ID del reembolso", example = "1")
    private Long id;

    @Schema(description = "Importe del reembolso", example = "25.50")
    private BigDecimal amount;

    @Schema(description = "Motivo del reembolso", example = "Producto defectuoso")
    private String reason;

    @Schema(description = "Fecha de creación del reembolso")
    private LocalDateTime createdAt;
}
