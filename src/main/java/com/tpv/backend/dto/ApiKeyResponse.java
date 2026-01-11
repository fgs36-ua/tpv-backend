package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta con la nueva API Key generada")
public class ApiKeyResponse {

    @Schema(description = "Nueva API Key secreta. ¡Guárdala! No se mostrará de nuevo.", 
            example = "sk_550e8400-e29b-41d4-a716-446655440000")
    private String apiKeySecret;

    @Schema(description = "Mensaje informativo", 
            example = "API Key regenerada exitosamente. Guarda esta clave, no se mostrará de nuevo.")
    private String message;
}
