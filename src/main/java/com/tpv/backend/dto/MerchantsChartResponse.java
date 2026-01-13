package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de estadísticas de nuevos comercios para gráfica")
public class MerchantsChartResponse {

    @Schema(description = "Período seleccionado", example = "MONTH")
    private String period;

    @Schema(description = "Datos de nuevos registros por día")
    private List<AdminChartDataPoint> data;

    @Schema(description = "Total de nuevos comercios en el período", example = "15")
    private Long totalNewMerchants;
}
