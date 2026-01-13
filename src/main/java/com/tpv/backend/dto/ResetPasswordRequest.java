package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para restablecer contraseña con token")
public class ResetPasswordRequest {
    @Schema(description = "Token de recuperación recibido por email", example = "abc123def456")
    private String token;

    @Schema(description = "Nueva contraseña", example = "nuevaContraseñaSegura123")
    private String newPassword;
}