package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Estadísticas de valoraciones de un técnico")
public class TechnicianRatingStatsResponse {

    @Schema(description = "ID del técnico", example = "1")
    private Integer technicianId;

    @Schema(description = "Nombre del técnico", example = "Juan Pérez")
    private String technicianName;

    @Schema(description = "Promedio de valoraciones (1-5)", example = "4.5")
    private Double averageRating;

    @Schema(description = "Número total de valoraciones", example = "25")
    private Long totalRatings;

    @Schema(description = "Lista de valoraciones recientes")
    private List<RatingResponse> ratings;
}
