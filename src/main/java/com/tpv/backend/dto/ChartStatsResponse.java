package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de estadísticas para gráfica de líneas/barras")
public class ChartStatsResponse {

    @Schema(description = "Período seleccionado", example = "WEEK")
    private String period;

    @Schema(description = "Datos por día/período")
    private List<ChartDataPoint> data;

    @Schema(description = "Totales del período")
    private ChartTotals totals;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartTotals {
        @Schema(description = "Total de ingresos brutos", example = "1250.00")
        private BigDecimal totalIncome;

        @Schema(description = "Total de reembolsos", example = "120.00")
        private BigDecimal totalRefunds;

        @Schema(description = "Ingresos netos totales", example = "1130.00")
        private BigDecimal netIncome;

        @Schema(description = "Número de transacciones completadas", example = "45")
        private Long transactionCount;
    }
}
