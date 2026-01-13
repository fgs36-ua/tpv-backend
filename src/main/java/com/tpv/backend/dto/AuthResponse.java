package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Respuesta de autenticación exitosa")
public class AuthResponse {
    @Schema(description = "Token JWT para autenticación", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token;

    @Schema(description = "Rol del usuario autenticado", example = "MERCHANT", allowableValues = {"MERCHANT", "ADMIN", "SUPPORT"})
    private String role;

    @Schema(description = "ID del usuario autenticado", example = "1")
    private Integer userId;
}