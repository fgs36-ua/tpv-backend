package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con información de una valoración")
public class RatingResponse {

    @Schema(description = "ID de la valoración", example = "1")
    private Long id;

    @Schema(description = "ID del ticket asociado", example = "10")
    private Long ticketId;

    @Schema(description = "Asunto del ticket", example = "Error al procesar pago")
    private String ticketSubject;

    @Schema(description = "Nombre del comercio que valoró", example = "Tienda ABC")
    private String merchantName;

    @Schema(description = "Puntuación del 1 al 5", example = "5")
    private Integer rating;

    @Schema(description = "Comentario u observaciones", example = "Excelente atención")
    private String comment;

    @Schema(description = "Fecha de la valoración")
    private LocalDateTime createdAt;
}
