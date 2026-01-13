package com.tpv.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Petición para cambiar la contraseña del usuario")
public class ChangePasswordRequest {
    @NotBlank
    @Schema(description = "Contraseña actual", example = "contraseñaActual123")
    private String oldPassword;

    @NotBlank
    @Schema(description = "Nueva contraseña", example = "nuevaContraseñaSegura456")
    private String newPassword;
}