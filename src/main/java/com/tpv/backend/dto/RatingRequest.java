package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para valorar a un técnico tras el cierre de un ticket")
public class RatingRequest {

    @NotNull(message = "El ID del ticket es obligatorio")
    @Schema(description = "ID del ticket cerrado a valorar", example = "1")
    private Long ticketId;

    @NotNull(message = "La valoración es obligatoria")
    @Min(value = 1, message = "La valoración mínima es 1")
    @Max(value = 5, message = "La valoración máxima es 5")
    @Schema(description = "Puntuación del 1 al 5", example = "5", minimum = "1", maximum = "5")
    private Integer rating;

    @Schema(description = "Comentario u observaciones opcionales", example = "Muy buen servicio, resolvió mi problema rápidamente")
    private String comment;
}
