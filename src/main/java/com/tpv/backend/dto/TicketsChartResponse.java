package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de estadísticas de tickets para gráfica")
public class TicketsChartResponse {

    @Schema(description = "Período seleccionado", example = "MONTH")
    private String period;

    @Schema(description = "Datos de tickets por día")
    private List<TicketDataPoint> data;

    @Schema(description = "Totales del período")
    private TicketTotals totals;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketDataPoint {
        @Schema(description = "Fecha del dato", example = "2026-01-13")
        private LocalDate date;

        @Schema(description = "Tickets abiertos ese día", example = "3")
        private Long opened;

        @Schema(description = "Tickets cerrados ese día", example = "2")
        private Long closed;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketTotals {
        @Schema(description = "Total tickets abiertos en el período", example = "25")
        private Long totalOpened;

        @Schema(description = "Total tickets cerrados en el período", example = "20")
        private Long totalClosed;
    }
}
