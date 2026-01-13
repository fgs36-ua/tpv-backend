package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para crear un nuevo ticket de soporte")
public class TicketRequest {
    @NotNull
    @Schema(description = "ID del comercio que abre el ticket", example = "1")
    private Integer merchantId;

    @NotBlank
    @Schema(description = "Asunto del problema", example = "Error al procesar tarjeta VISA")
    private String subject;

    @NotBlank
    @Schema(description = "Descripción detallada", example = "Ayer a las 10:00 intenté cobrar y salió error 500.")
    private String description;
}