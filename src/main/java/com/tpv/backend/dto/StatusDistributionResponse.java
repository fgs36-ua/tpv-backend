package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de distribución de estados para gráfica de pie")
public class StatusDistributionResponse {

    @Schema(description = "Período seleccionado", example = "MONTH")
    private String period;

    @Schema(description = "Distribución por estado")
    private Map<String, StatusCount> distribution;

    @Schema(description = "Total de transacciones en el período", example = "53")
    private Long total;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusCount {
        @Schema(description = "Número de transacciones en este estado", example = "45")
        private Long count;

        @Schema(description = "Monto total de transacciones en este estado", example = "2350.00")
        private BigDecimal amount;
    }
}
