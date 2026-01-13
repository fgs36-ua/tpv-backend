package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Punto de datos para gráficas")
public class ChartDataPoint {

    @Schema(description = "Fecha del dato", example = "2026-01-13")
    private LocalDate date;

    @Schema(description = "Ingresos brutos del período", example = "250.50")
    private BigDecimal income;

    @Schema(description = "Total de reembolsos del período", example = "30.00")
    private BigDecimal refunds;

    @Schema(description = "Ingresos netos (income - refunds)", example = "220.50")
    private BigDecimal netIncome;
}
