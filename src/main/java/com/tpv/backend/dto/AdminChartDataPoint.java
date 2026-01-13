package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Punto de datos para gráficas de admin")
public class AdminChartDataPoint {

    @Schema(description = "Fecha del dato", example = "2026-01-13")
    private LocalDate date;

    @Schema(description = "Valor del dato", example = "5")
    private Long value;
}
