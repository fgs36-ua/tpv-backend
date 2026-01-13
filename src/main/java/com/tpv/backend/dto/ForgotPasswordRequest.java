package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición de recuperación de contraseña")
public class ForgotPasswordRequest {
    @Schema(description = "Email de la cuenta a recuperar", example = "usuario@ejemplo.com")
    private String email;
}